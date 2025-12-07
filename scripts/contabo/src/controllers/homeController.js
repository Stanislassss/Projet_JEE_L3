import pool from "../config/database.js"

/**
 * Service de classement avancé avec distance binning
 * Inspiré par DoorDash, Uber, et les meilleures pratiques de recherche géo-locale
 */
class AdvancedRankingService {
  /**
   * Distance bins: zones progressives en km
   * Chaque zone représente une priorité différente
   */
  static DISTANCE_BINS = [
    { min: 0, max: 1, priority: 1, label: "très proche" },
    { min: 1, max: 5, priority: 2, label: "proche" },
    { min: 5, max: 10, priority: 3, label: "moyen" },
    { min: 10, max: 25, priority: 4, label: "loin" },
    { min: 25, max: 999999, priority: 5, label: "très loin" },
  ]

  /**
   * Calcule la distance Haversine (formule précise)
   */
  static calculateDistance(lat1, lon1, lat2, lon2) {
    if (!lat1 || !lon1 || !lat2 || !lon2) return 999999

    try {
      const R = 6371 // km
      const toRad = (deg) => (deg * Math.PI) / 180
      const dlat = toRad(lat2 - lat1)
      const dlon = toRad(lon2 - lon1)
      const a =
        Math.sin(dlat / 2) * Math.sin(dlat / 2) +
        Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dlon / 2) * Math.sin(dlon / 2)
      const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
      return R * c
    } catch (err) {
      console.error("[AdvancedRankingService] Distance calc error:", err)
      return 999999
    }
  }

  /**
   * Détermine le bin de distance
   */
  static getDistanceBin(distance) {
    return this.DISTANCE_BINS.find((bin) => distance >= bin.min && distance < bin.max) || this.DISTANCE_BINS[4]
  }

  /**
   * Valide une coordonnée GPS
   */
  static isValidLocation(lat, lon) {
    return (
      lat !== null &&
      lat !== undefined &&
      lon !== null &&
      lon !== undefined &&
      typeof lat === "number" &&
      typeof lon === "number" &&
      Math.abs(lat) <= 90 &&
      Math.abs(lon) <= 180
    )
  }

  /**
   * Interleave intelligent: au lieu de retourner produits bloq par fournisseur,
   * on les distribue équitablement par bin de distance
   */
  static interleaveProducts(products, maxProductsPerSupplierPerBin = 2) {
    // Grouper par (bin + fournisseur)
    const grouped = new Map()

    products.forEach((product) => {
      const key = `${product.distance_bin}_${product.supplier_id}`
      if (!grouped.has(key)) grouped.set(key, [])
      grouped.get(key).push(product)
    })

    // Limiter produits par groupe
    const limited = new Map()
    grouped.forEach((items, key) => {
      limited.set(key, items.slice(0, maxProductsPerSupplierPerBin))
    })

    // Interleaver par bin: prendre 1-2 produits de chaque fournisseur dans chaque bin
    const result = []
    const bins = [1, 2, 3, 4, 5] // Bins de priorité

    for (const bin of bins) {
      const binProducts = Array.from(limited.values()).filter((items) => items[0]?.distance_bin === bin)

      if (binProducts.length === 0) continue

      // Round-robin: prendre 1 produit de chaque fournisseur
      let hasProducts = true
      let idx = 0

      while (hasProducts) {
        hasProducts = false
        for (const supplierProducts of binProducts) {
          if (idx < supplierProducts.length) {
            result.push(supplierProducts[idx])
            hasProducts = true
          }
        }
        idx++
      }
    }

    return result
  }
}

// =========================================================================
// 1. HOME DATA - AVEC DISTANCE BINNING ET INTERLEAVING
// =========================================================================
export const getHomeData = async (req, res, next) => {
  try {
    const { latitude, longitude, limit = 100, offset = 0, categoryId, search } = req.query

    const hasUserLocation = AdvancedRankingService.isValidLocation(
      Number.parseFloat(latitude),
      Number.parseFloat(longitude),
    )
    const userLat = hasUserLocation ? Number.parseFloat(latitude) : null
    const userLng = hasUserLocation ? Number.parseFloat(longitude) : null

    // 1. STATS GLOBALES
    const statsQuery = `
      SELECT 
        (SELECT COUNT(*) FROM fournisseurs WHERE actif = true) as total_suppliers,
        (SELECT COUNT(*) FROM produits WHERE actif = true) as total_products
    `
    const statsResult = await pool.query(statsQuery)

    // 2. CATÉGORIES
    const categoriesQuery = `
      SELECT 
        fc.id, fc.nom, fc.description,
        COUNT(f.id) as suppliers_count
      FROM fournisseur_categories fc
      LEFT JOIN fournisseurs f ON f.categorie_fournisseur_id = fc.id AND f.actif = true
      GROUP BY fc.id
      ORDER BY suppliers_count DESC, fc.nom
    `
    const categoriesResult = await pool.query(categoriesQuery)

    // 3. PRODUITS - DISTANCE BINNING + INTERLEAVING
    let productsQuery = `
      SELECT 
        p.id, p.fournisseur_id, p.categorie_id, p.nom, p.description,
        p.prix, p.promo_pourcentage, p.actif, p.created_at,
        c.nom as categorie_nom,
        f.id as supplier_id, f.nom as fournisseur_nom, f.logo_path as fournisseur_logo, f.devise,
        f.latitude as supplier_latitude, f.longitude as supplier_longitude,
        COALESCE(
          json_agg(
            json_build_object('id', pi.id, 'image_path', pi.image_path, 'ordre', pi.ordre)
            ORDER BY pi.ordre
          ) FILTER (WHERE pi.id IS NOT NULL),
          '[]'
        ) as images,
        
        ROW_NUMBER() OVER (
          PARTITION BY f.id 
          ORDER BY p.created_at DESC
        ) as product_rank
        
      FROM produits p
      LEFT JOIN categories c ON p.categorie_id = c.id
      LEFT JOIN fournisseurs f ON p.fournisseur_id = f.id
      LEFT JOIN produit_images pi ON p.id = pi.produit_id
      WHERE p.actif = true 
        AND f.actif = true
        AND pi.id IS NOT NULL
    `

    const queryParams = []
    let paramCounter = 1

    // Ajouter filtre recherche
    if (search) {
      queryParams.push(`%${search}%`)
      productsQuery += ` AND (p.nom ILIKE $${paramCounter} OR p.description ILIKE $${paramCounter})`
      paramCounter++
    }

    // Ajouter filtre catégorie
    if (categoryId) {
      queryParams.push(categoryId)
      productsQuery += ` AND f.categorie_fournisseur_id = $${paramCounter}`
      paramCounter++
    }

    productsQuery += `
      GROUP BY p.id, c.nom, f.id, f.nom, f.logo_path, f.devise, f.latitude, f.longitude
      ORDER BY 
        ${hasUserLocation ? `f.latitude IS NOT NULL DESC,` : ""}
        f.created_at DESC,
        product_rank ASC
      LIMIT 500
    `

    queryParams.push(limit, offset)
    const productsResult = await pool.query(productsQuery)

    const productsWithDistance = productsResult.rows.map((p) => {
      let distance = 999999
      let distanceBin = 5

      if (hasUserLocation && AdvancedRankingService.isValidLocation(p.supplier_latitude, p.supplier_longitude)) {
        distance = AdvancedRankingService.calculateDistance(userLat, userLng, p.supplier_latitude, p.supplier_longitude)
        distanceBin = AdvancedRankingService.getDistanceBin(distance).priority
      }

      return {
        ...p,
        distance: Math.round(distance * 100) / 100,
        distance_bin: distanceBin,
      }
    })

    // Interleaver les produits
    const interleavedProducts = AdvancedRankingService.interleaveProducts(productsWithDistance)

    // Nettoyer les colonnes internes
    const cleanedProducts = interleavedProducts
      .slice(0, limit)
      .map(({ supplier_latitude, supplier_longitude, product_rank, distance_bin, ...p }) => p)

    


        // 4. Fournisseurs (Logique conservée)
    let suppliersResult
    const suppliersBaseQuery = `
        SELECT 
          f.id, f.nom, f.slogan, f.logo_path, f.ville, f.latitude, f.longitude,
          fc.nom as categorie_fournisseur_nom,
          (SELECT COUNT(*) FROM produits WHERE fournisseur_id = f.id AND actif = true) as produits_count
          ${latitude && longitude ? `,
          (6371 * acos(
              cos(radians($1)) * cos(radians(f.latitude)) *
              cos(radians(f.longitude) - radians($2)) +
              sin(radians($1)) * sin(radians(f.latitude))
          )) AS distance` : ""}
        FROM fournisseurs f
        LEFT JOIN fournisseur_categories fc ON f.categorie_fournisseur_id = fc.id
        WHERE f.actif = true 
        ${categoryId ? `AND f.categorie_fournisseur_id = $${latitude && longitude ? 3 : 1}` : ""}
        ORDER BY ${latitude && longitude ? "distance ASC" : "f.created_at DESC"}
        LIMIT 20
    `
    const suppliersParams = []
    if (latitude && longitude) suppliersParams.push(latitude, longitude)
    if (categoryId) suppliersParams.push(categoryId)
    
    suppliersResult = await pool.query(suppliersBaseQuery, suppliersParams)

    // 5. NOUVEAUX PRODUITS (derniers 30 jours, avec image)
    const newProductsQuery = `
      SELECT 
        p.id, p.nom, p.prix, p.promo_pourcentage, p.fournisseur_id, p.created_at,
        f.nom as fournisseur_nom, f.devise,
        json_build_array(json_build_object('image_path', pi.image_path)) as images
      FROM produits p
      INNER JOIN produit_images pi ON p.id = pi.produit_id
      LEFT JOIN fournisseurs f ON p.fournisseur_id = f.id
      WHERE p.actif = true AND f.actif = true
        AND p.created_at >= NOW() - INTERVAL '30 days'
      ORDER BY p.created_at DESC
      LIMIT 10
    `
    const newProductsResult = await pool.query(newProductsQuery)

    // 6. PRODUITS TENDANCES (aléatoires avec image)
    const trendingProductsQuery = `
      SELECT 
        p.id, p.nom, p.prix, p.promo_pourcentage, p.fournisseur_id,
        f.nom as fournisseur_nom, f.devise,
        json_build_array(json_build_object('image_path', pi.image_path)) as images
      FROM produits p
      INNER JOIN produit_images pi ON p.id = pi.produit_id
      LEFT JOIN fournisseurs f ON p.fournisseur_id = f.id
      WHERE p.actif = true AND f.actif = true
      ORDER BY RANDOM()
      LIMIT 10
    `
    const trendingProductsResult = await pool.query(trendingProductsQuery)

    res.json({
      success: true,
      data: {
        stats: statsResult.rows[0],
        categories: categoriesResult.rows,
        products: cleanedProducts,
        suppliers: suppliersResult.rows,
        newProducts: newProductsResult.rows,
        trendingProducts: trendingProductsResult.rows,
        meta: {
          userHasLocation: hasUserLocation,
          distanceBinning: AdvancedRankingService.DISTANCE_BINS.map((b) => ({
            range: `${b.min}-${b.max}km`,
            label: b.label,
            priority: b.priority,
          })),
          timestamp: new Date().toISOString(),
        },
      },
    })
  } catch (error) {
    console.error("[getHomeData] Erreur:", error)
    next(error)
  }
}

// =========================================================================
// 2. DÉTAILS FOURNISSEUR + PRODUITS
// =========================================================================
export const getSupplierDetails = async (req, res, next) => {
  try {
    const { id } = req.params
    const { latitude, longitude } = req.query

    const hasUserLocation = AdvancedRankingService.isValidLocation(
      Number.parseFloat(latitude),
      Number.parseFloat(longitude),
    )
    const userLat = hasUserLocation ? Number.parseFloat(latitude) : null
    const userLng = hasUserLocation ? Number.parseFloat(longitude) : null

    // 1. Infos fournisseur
    const supplierQuery = `
      SELECT 
        f.*,
        fc.nom as categorie_fournisseur_nom,
        (SELECT COUNT(*) FROM produits WHERE fournisseur_id = f.id AND actif = true) as produits_count
      FROM fournisseurs f
      LEFT JOIN fournisseur_categories fc ON f.categorie_fournisseur_id = fc.id
      WHERE f.id = $1 AND f.actif = true
    `
    const supplierResult = await pool.query(supplierQuery, [id])

    if (supplierResult.rows.length === 0) {
      return res.status(404).json({
        success: false,
        error: { message: "Fournisseur non trouvé" },
      })
    }

    const supplier = supplierResult.rows[0]

    // 2. Produits du fournisseur (avec images obligatoires)
    const productsQuery = `
      SELECT 
        p.id, p.nom, p.prix, p.promo_pourcentage, p.description,
        p.created_at,
        f.devise,
        COALESCE(
          json_agg(
            json_build_object('image_path', pi.image_path) ORDER BY pi.ordre
          ) FILTER (WHERE pi.id IS NOT NULL),
          '[]'
        ) as images
      FROM produits p
      LEFT JOIN fournisseurs f ON p.fournisseur_id = f.id
      LEFT JOIN produit_images pi ON p.id = pi.produit_id
      WHERE p.fournisseur_id = $1 AND p.actif = true AND pi.id IS NOT NULL
      GROUP BY p.id, f.devise
      ORDER BY p.created_at DESC
      LIMIT 20
    `
    const productsResult = await pool.query(productsQuery, [id])

    // Calculer distance fournisseur
    let supplierDistance = null
    if (hasUserLocation && AdvancedRankingService.isValidLocation(supplier.latitude, supplier.longitude)) {
      supplierDistance =
        Math.round(
          AdvancedRankingService.calculateDistance(userLat, userLng, supplier.latitude, supplier.longitude) * 100,
        ) / 100
    }

    res.json({
      success: true,
      data: {
        supplier: { ...supplier, distance: supplierDistance },
        products: productsResult.rows,
        meta: {
          userHasLocation: hasUserLocation,
          supplierHasLocation: supplier.latitude !== null && supplier.longitude !== null,
          timestamp: new Date().toISOString(),
        },
      },
    })
  } catch (error) {
    console.error("[getSupplierDetails] Erreur:", error)
    next(error)
  }
}

// =========================================================================
// 3. RECHERCHE AVANCÉE (distance binning + pertinence)
// =========================================================================
export const searchProducts = async (req, res, next) => {
  try {
    const { q, latitude, longitude, categoryId, limit = 50, offset = 0 } = req.query

    if (!q || q.trim().length < 2) {
      return res.status(400).json({
        success: false,
        error: { message: "Requête de recherche invalide (min 2 caractères)" },
      })
    }

    const hasUserLocation = AdvancedRankingService.isValidLocation(
      Number.parseFloat(latitude),
      Number.parseFloat(longitude),
    )
    const userLat = hasUserLocation ? Number.parseFloat(latitude) : null
    const userLng = hasUserLocation ? Number.parseFloat(longitude) : null

    const searchTerm = `%${q.trim()}%`
    const params = []
    let paramCounter = 1

    let searchQuery = `
      SELECT 
        p.id, p.nom, p.description, p.prix, p.promo_pourcentage, p.created_at,
        f.id as supplier_id, f.nom as fournisseur_nom, f.devise,
        f.latitude as supplier_latitude, f.longitude as supplier_longitude,
        COALESCE(
          json_agg(
            json_build_object('image_path', pi.image_path) ORDER BY pi.ordre
          ) FILTER (WHERE pi.id IS NOT NULL),
          '[]'
        ) as images,
        
        CASE 
          WHEN p.nom ILIKE $${paramCounter} THEN 10
          WHEN p.description ILIKE $${paramCounter} THEN 5
          ELSE 1
        END as relevance_score
        
      FROM produits p
      LEFT JOIN fournisseurs f ON p.fournisseur_id = f.id
      LEFT JOIN produit_images pi ON p.id = pi.produit_id
      WHERE p.actif = true AND f.actif = true
        AND (p.nom ILIKE $${paramCounter} OR p.description ILIKE $${paramCounter})
        AND pi.id IS NOT NULL
    `

    params.push(searchTerm)
    paramCounter++

    if (categoryId) {
      params.push(categoryId)
      searchQuery += ` AND p.categorie_id = $${paramCounter}`
      paramCounter++
    }

    searchQuery += `
      GROUP BY p.id, f.id, f.nom, f.devise, f.latitude, f.longitude
      ORDER BY 
        relevance_score DESC,
        ${hasUserLocation ? "f.latitude IS NOT NULL DESC," : ""}
        p.created_at DESC
      LIMIT $${paramCounter} OFFSET $${paramCounter + 1}
    `

    params.push(limit, offset)
    const result = await pool.query(searchQuery, params)

    const productsWithDistance = result.rows.map((p) => {
      let distance = 999999
      let distanceBin = 5

      if (hasUserLocation && AdvancedRankingService.isValidLocation(p.supplier_latitude, p.supplier_longitude)) {
        distance = AdvancedRankingService.calculateDistance(userLat, userLng, p.supplier_latitude, p.supplier_longitude)
        distanceBin = AdvancedRankingService.getDistanceBin(distance).priority
      }

      return {
        ...p,
        distance: Math.round(distance * 100) / 100,
        distance_bin: distanceBin,
      }
    })

    // Nettoyer colonnes internes
    const cleanedResults = productsWithDistance.map(
      ({ supplier_latitude, supplier_longitude, relevance_score, distance_bin, ...p }) => p,
    )

    res.json({
      success: true,
      data: cleanedResults,
      meta: {
        total: result.rows.length,
        hasUserLocation,
        timestamp: new Date().toISOString(),
      },
    })
  } catch (error) {
    console.error("[searchProducts] Erreur:", error)
    next(error)
  }
}


import pool from "../config/database.js"

export const getSupplierDetails = async (req, res, next) => {
  try {
    const { id } = req.params
    const { latitude, longitude, search, categoryId, limit = 20, offset = 0 } = req.query

    // Détails du fournisseur
    const supplierQuery = `
      SELECT 
        f.id,
        f.nom,
        f.email,
        f.numero,
        f.slogan,
        f.logo_path,
        f.icone_path,
        f.message_bienvenue,
        f.devise,
        f.latitude,
        f.longitude,
        f.adresse,
        f.ville,
        f.pays,
        f.created_at,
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

    // Distance si coordonnées fournies
    let distance = null
    if (latitude && longitude && supplierResult.rows[0].latitude && supplierResult.rows[0].longitude) {
      const distanceQuery = `
        SELECT (
          6371 * acos(
            cos(radians($1)) * cos(radians($2)) *
            cos(radians($3) - radians($4)) +
            sin(radians($1)) * sin(radians($2))
          )
        ) AS distance
      `
      const distanceResult = await pool.query(distanceQuery, [
        latitude,
        supplierResult.rows[0].latitude,
        longitude,
        supplierResult.rows[0].longitude,
      ])
      distance = distanceResult.rows[0].distance
    }

    // Catégories du fournisseur
    const categoriesQuery = `
      SELECT 
        c.id,
        c.nom,
        COUNT(DISTINCT p.id) as produits_count
      FROM categories c
      LEFT JOIN produits p ON c.id = p.categorie_id AND p.actif = true
      WHERE c.fournisseur_id = $1
      GROUP BY c.id, c.nom
      ORDER BY produits_count DESC, c.nom
    `

    const categoriesResult = await pool.query(categoriesQuery, [id])

    // Produits du fournisseur avec filtres
    let productsQuery = `
      SELECT 
        p.id,
        p.nom,
        p.description,
        p.prix,
        p.promo_pourcentage,
        p.categorie_id,
        p.created_at,
        c.nom as categorie_nom,
        f.devise,
        COALESCE(
          json_agg(
            json_build_object(
              'id', pi.id,
              'image_path', pi.image_path,
              'ordre', pi.ordre
            ) ORDER BY pi.ordre
          ) FILTER (WHERE pi.id IS NOT NULL),
          '[]'
        ) as images
      FROM produits p
      LEFT JOIN categories c ON p.categorie_id = c.id
      LEFT JOIN fournisseurs f ON p.fournisseur_id = f.id
      LEFT JOIN produit_images pi ON p.id = pi.produit_id
      WHERE p.fournisseur_id = $1 AND p.actif = true
    `

    const queryParams = [id]
    let paramCounter = 2

    if (search) {
      queryParams.push(`%${search}%`)
      productsQuery += ` AND (p.nom ILIKE $${paramCounter} OR p.description ILIKE $${paramCounter})`
      paramCounter++
    }

    if (categoryId) {
      queryParams.push(categoryId)
      productsQuery += ` AND p.categorie_id = $${paramCounter}`
      paramCounter++
    }

    productsQuery += `
      GROUP BY p.id, c.nom, f.devise
      ORDER BY p.created_at DESC
      LIMIT $${paramCounter} OFFSET $${paramCounter + 1}
    `

    queryParams.push(limit, offset)

    const productsResult = await pool.query(productsQuery, queryParams)

    res.json({
      success: true,
      data: {
        supplier: { ...supplierResult.rows[0], distance },
        categories: categoriesResult.rows,
        products: productsResult.rows,
      },
    })
  } catch (error) {
    next(error)
  }
}

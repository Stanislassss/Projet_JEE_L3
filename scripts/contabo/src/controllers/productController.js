import pool from "../config/database.js"

export const getProductDetails = async (req, res, next) => {
  try {
    const { id } = req.params

    const productQuery = `
      SELECT 
        p.id,
        p.fournisseur_id,
        p.categorie_id,
        p.nom,
        p.description,
        p.prix,
        p.promo_pourcentage,
        p.actif,
        p.created_at,
        c.nom as categorie_nom,
        f.nom as fournisseur_nom,
        f.numero as fournisseur_numero,
        f.logo_path as fournisseur_logo,
        f.devise,
        f.latitude as fournisseur_latitude,
        f.longitude as fournisseur_longitude,
        f.adresse as fournisseur_adresse,
        f.ville as fournisseur_ville,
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
      WHERE p.id = $1 AND p.actif = true AND f.actif = true
      GROUP BY p.id, c.nom, f.nom, f.numero, f.logo_path, f.devise, 
               f.latitude, f.longitude, f.adresse, f.ville
    `

    const productResult = await pool.query(productQuery, [id])

    if (productResult.rows.length === 0) {
      return res.status(404).json({
        success: false,
        error: { message: "Produit non trouvé" },
      })
    }

    // Produits similaires (même catégorie)
    const similarProductsQuery = `
      SELECT 
        p.id,
        p.nom,
        p.prix,
        p.promo_pourcentage,
        p.fournisseur_id,
        f.nom as fournisseur_nom,
        f.devise,
        pi.image_path
      FROM produits p
      LEFT JOIN fournisseurs f ON p.fournisseur_id = f.id
      LEFT JOIN LATERAL (
        SELECT image_path 
        FROM produit_images 
        WHERE produit_id = p.id 
        ORDER BY ordre 
        LIMIT 1
      ) pi ON true
      WHERE p.categorie_id = $1 
        AND p.id != $2 
        AND p.actif = true 
        AND f.actif = true
      ORDER BY RANDOM()
      LIMIT 6
    `

    const similarProductsResult = await pool.query(similarProductsQuery, [productResult.rows[0].categorie_id, id])

    // Autres produits du même fournisseur
    const supplierProductsQuery = `
      SELECT 
        p.id,
        p.nom,
        p.prix,
        p.promo_pourcentage,
        f.devise,
        pi.image_path
      FROM produits p
      LEFT JOIN fournisseurs f ON p.fournisseur_id = f.id
      LEFT JOIN LATERAL (
        SELECT image_path 
        FROM produit_images 
        WHERE produit_id = p.id 
        ORDER BY ordre 
        LIMIT 1
      ) pi ON true
      WHERE p.fournisseur_id = $1 
        AND p.id != $2 
        AND p.actif = true
      ORDER BY p.created_at DESC
      LIMIT 6
    `

    const supplierProductsResult = await pool.query(supplierProductsQuery, [productResult.rows[0].fournisseur_id, id])

    res.json({
      success: true,
      data: {
        product: productResult.rows[0],
        similarProducts: similarProductsResult.rows,
        supplierProducts: supplierProductsResult.rows,
      },
    })
  } catch (error) {
    next(error)
  }
}

import express from "express"
import homeRoutes from "./homeRoutes.js"
import productRoutes from "./productRoutes.js"
import supplierRoutes from "./supplierRoutes.js"

const router = express.Router()

// Health check
router.get("/health", (req, res) => {
  res.json({ status: "ok", timestamp: new Date().toISOString() })
})

router.use("/api/v1", homeRoutes)
router.use("/api/v1/products", productRoutes)
router.use("/api/v1/suppliers", supplierRoutes)

export default router

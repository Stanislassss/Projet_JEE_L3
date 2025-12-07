import express from "express"
import { getProductDetails } from "../controllers/productController.js"

const router = express.Router()

router.get("/:id", getProductDetails)

export default router

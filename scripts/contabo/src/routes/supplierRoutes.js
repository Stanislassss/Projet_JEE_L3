import express from "express"
import { getSupplierDetails } from "../controllers/supplierController.js"

const router = express.Router()

router.get("/:id", getSupplierDetails)

export default router

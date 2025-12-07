import express from "express"
import cors from "cors"
import helmet from "helmet"
import compression from "compression"
import morgan from "morgan"
import rateLimit from "express-rate-limit"
import path from "path" // Import nécessaire
import { fileURLToPath } from "url" // Import nécessaire
import { config } from "./config/index.js"
import routes from "./routes/index.js"
import { errorHandler, notFound } from "./middleware/errorHandler.js"

// Configuration pour __dirname en ES Modules
const __filename = fileURLToPath(import.meta.url)
const __dirname = path.dirname(__filename)

const app = express()

// 1. IMPORTANT : Configuration pour Ngrok et les proxies
// Sans ça, rateLimit bloque les requêtes et génère des erreurs
app.set('trust proxy', 1)

// Security middleware
app.use(
  helmet({
    // 2. IMPORTANT : Autorise le chargement des images depuis une autre source (mobile)
    crossOriginResourcePolicy: { policy: "cross-origin" },
  })
)

app.use(
  cors({
    origin: config.allowedOrigins,
    credentials: true,
  }),
)

// Rate limiting
const limiter = rateLimit({
  windowMs: 15 * 60 * 1000, // 15 minutes
  max: 100, // limit each IP
  message: "Trop de requêtes, veuillez réessayer plus tard.",
  standardHeaders: true, // Retourne les infos de rate limit dans les headers
  legacyHeaders: false,
})
app.use("/api/", limiter)

// Body parsing middleware
app.use(express.json())
app.use(express.urlencoded({ extended: true }))

// Compression middleware
app.use(compression())

// Logging middleware
if (config.nodeEnv === "development") {
  app.use(morgan("dev"))
} else {
  app.use(morgan("combined"))
}

// 3. IMPORTANT : Servir le dossier uploads
// Cette ligne fait correspondre l'URL "/uploads/..." au dossier physique "../public/uploads/..."
// Cela gère automatiquement /uploads/produits, /uploads/fournisseurs, etc.
app.use("/uploads", express.static(path.join(__dirname, "../public/uploads")))

// Routes
app.use(routes)

// Error handling
app.use(notFound)
app.use(errorHandler)

export default app

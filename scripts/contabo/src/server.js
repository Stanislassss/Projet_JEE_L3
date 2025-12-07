import app from "./app.js"
import { config } from "./config/index.js"
import pool from "./config/database.js"

const PORT = config.port

// Test de connexion à la base de données avant de démarrer le serveur
pool.query("SELECT NOW()", (err, res) => {
  if (err) {
    console.error("❌ Unable to connect to database:", err)
    process.exit(1)
  }
  console.log("✅ Database connection verified")

  // Démarrage du serveur
  app.listen(PORT, () => {
    console.log(`🚀 Server running on port ${PORT} in ${config.nodeEnv} mode`)
    console.log(`📍 API available at http://localhost:${PORT}/api/v1`)
  })
})

// Gestion des erreurs non capturées
process.on("unhandledRejection", (err) => {
  console.error("❌ Unhandled Rejection:", err)
  process.exit(1)
})

process.on("uncaughtException", (err) => {
  console.error("❌ Uncaught Exception:", err)
  process.exit(1)
})

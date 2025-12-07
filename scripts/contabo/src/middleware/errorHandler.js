export const errorHandler = (err, req, res, next) => {
  console.error("Error:", err)

  const statusCode = err.statusCode || 500
  const message = err.message || "Erreur interne du serveur"

  res.status(statusCode).json({
    success: false,
    error: {
      message,
      ...(process.env.NODE_ENV === "development" && { stack: err.stack }),
    },
  })
}

export const notFound = (req, res, next) => {
  const error = new Error(`Route non trouvée - ${req.originalUrl}`)
  res.status(404)
  next(error)
}

package mx.edu.utng.arg.notificaciones
import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import mx.edu.utng.arg.notificaciones.MainActivity
import mx.edu.utng.arg.notificaciones.R
import mx.edu.utng.arg.notificaciones.NotificationMessage
import mx.edu.utng.notificaciones.NotificationRepository

class AppNotificationManager(private val context: Context) {

    // 🏪 Repositorio de mensajes
    private val repository = NotificationRepository()

    /**
     * 💌 Envía una notificación usando un objeto NotificationMessage
     */
    fun sendNotification(notificationMessage: NotificationMessage) {
        // Verificar permisos
        if (!checkNotificationPermission()) {
            println("⚠️ No hay permiso para enviar notificaciones")
            return
        }

        // Crear intent para abrir la app
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            // Pasar datos extras - ¡Como enviar un paquete con información! 📦
            putExtra("notification_id", notificationMessage.id)
            putExtra("category", notificationMessage.category.name)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationMessage.id, // Usar el ID del mensaje como request code
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // Construir la notificación
        val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(notificationMessage.title)
            .setContentText(notificationMessage.message)
            .setPriority(notificationMessage.priority)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(notificationMessage.message)
            )
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            // Color del LED (si el dispositivo lo soporta)
            .setLights(0xFF6200EE.toInt(), 1000, 500)
            .build()

        // Enviar
        try {
            NotificationManagerCompat.from(context).notify(
                notificationMessage.id,
                notification
            )
            println("✅ Notificación enviada: ${notificationMessage.title}")
        } catch (e: SecurityException) {
            println("❌ Error: ${e.message}")
        }
    }

    /**
     * 🎲 Envía una notificación aleatoria
     */
    fun sendRandomNotification() {
        val message = repository.getRandomMessage()
        sendNotification(message)
    }

    /**
     * 🏷️ Envía una notificación de una categoría específica
     */
    fun sendNotificationByCategory(category: mx.edu.utng.arg.notificaciones.NotificationCategory) {
        val messages = repository.getMessagesByCategory(category)
        if (messages.isNotEmpty()) {
            val message = messages.random()
            sendNotification(message)
        } else {
            println("⚠️ No hay mensajes en la categoría: $category")
        }
    }

    /**
     * 🔍 Verifica permisos
     */
    private fun checkNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * 📊 Obtiene estadísticas (útil para mostrar al usuario)
     */
    fun getAvailableMessagesCount(): Int {
        return repository.getAllMessages().size
    }
}
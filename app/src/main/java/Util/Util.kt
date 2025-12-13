package Util

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import cr.ac.utn.proyectoempleoscr.R

class Util {
    companion object {

        // Abre una Activity y (opcionalmente) envía un extra (por ejemplo un ID).
        // Ejemplo: Util.openActivity(this, MainPostJob::class.java, "EXTRA_JOB_ID", job.ID)
        fun openActivity(
            context: Context,
            objClass: Class<*>,
            extraName: String = "",
            value: String? = null
        ) {
            val intent = Intent(context, objClass).apply {
                // Si no mandás extraName, igual se va a intentar hacer putExtra("", value).
                // Si querés evitar eso, validá extraName antes (ver nota abajo).
                putExtra(extraName, value)
            }
            context.startActivity(intent)
        }

        // Muestra un diálogo de confirmación (Sí / No).
        // Si el usuario presiona “Sí”, ejecuta el callback.
        fun showDialogCondition(
            context: Context,
            questionText: String,
            callback: () -> Unit
        ) {
            val dialogBuilder = AlertDialog.Builder(context)
            dialogBuilder.setMessage(questionText)
                .setCancelable(false)
                .setPositiveButton(
                    context.getString(R.string.TextYes),
                    DialogInterface.OnClickListener { _, _ ->
                        callback()
                    }
                )
                .setNegativeButton(
                    context.getString(R.string.TextNo),
                    DialogInterface.OnClickListener { dialog, _ ->
                        dialog.cancel()
                    }
                )

            val alert = dialogBuilder.create()
            alert.setTitle(context.getString(R.string.TextTitleQuestion))
            alert.show()
        }
    }
}

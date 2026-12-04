package de.envire.jwankel.pitchtuner

import android.Manifest
import android.app.AlertDialog
import android.app.Dialog
import android.app.DialogFragment
import android.os.Bundle
import android.widget.Toast
import androidx.core.app.ActivityCompat

@Suppress("DEPRECATION") // android.app.DialogFragment is deprecated, kept for drop-in compatibility
class PermissionDeclarationDialogFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return AlertDialog.Builder(activity)
            .setMessage(R.string.need_permission_audio)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(Manifest.permission.RECORD_AUDIO),
                    MainActivity.PERMISSIONS_REQUEST_RECORD_AUDIO
                )
            }
            .setNegativeButton(android.R.string.cancel) { _, _ ->
                Toast.makeText(activity, R.string.audio_unavailable, Toast.LENGTH_SHORT).show()
            }
            .create()
    }
}

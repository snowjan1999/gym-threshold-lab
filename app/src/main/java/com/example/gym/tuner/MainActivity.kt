package com.example.gym.tuner

import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.facesdk.facerecognitionsdk.kit.FaceEngine
import com.facesdk.facerecognitionsdk.kit.ImageUtils

class MainActivity : AppCompatActivity() {
    private val out by lazy { label("Choose photos named person_1.jpg, person_2.jpg ... (same prefix = same person).") }

    private val pick = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris.size < 4) { out.text = "Pick at least four photos."; return@registerForActivityResult }
        out.text = "Comparing ${uris.size} photos..."
        FaceEngine.worker.execute {
            val items = uris.mapNotNull { uri ->
                val name = contentResolver.query(uri, null, null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(c.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)) else null
                } ?: return@mapNotNull null
                Tuner.read(name, ImageUtils.decodeUri(this, uri))
            }
            val points = TunerMath.sweep(Tuner.pairs(items))
            val eer = TunerMath.equalErrorPoint(points)
            val strict = TunerMath.lowestThresholdForFar(points, 0.001f)
            val text = buildString {
                appendLine("Faces read: ${items.size} of ${uris.size}")
                appendLine("Current setting: ${Policy.MATCH}")
                appendLine("Equal-error threshold: ${eer?.threshold?.let { "%.2f".format(it) }}")
                appendLine("Lowest threshold with FAR <= 0.1%: ${strict?.threshold?.let { "%.2f".format(it) } ?: "none in range"}")
                appendLine()
                points.filterIndexed { i, _ -> i % 5 == 0 }.forEach {
                    appendLine("%.2f   FAR %.3f   FRR %.3f".format(it.threshold, it.far, it.frr))
                }
            }
            runOnUiThread { out.text = text }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(screen(label("Gym turnstile"), button("Choose photos") { pick.launch("image/*") }, out))
    }
}

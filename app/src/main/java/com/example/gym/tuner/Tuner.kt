package com.example.gym.tuner

import android.graphics.Bitmap
import com.facesdk.facerecognitionsdk.kit.FaceDetector

/** Compares every pair in a batch. Photos named person_1, person_2 ... count as the same person. */
object Tuner {
    class Item(val person: String, val template: ByteArray)

    fun personOf(fileName: String): String = fileName.substringBeforeLast('.').substringBeforeLast('_')

    fun read(name: String, bitmap: Bitmap): Item? {
        val face = FaceDetector.detect(bitmap).singleOrNull() ?: return null
        val template = FaceDetector.template(bitmap, face) ?: return null
        return Item(personOf(name), template)
    }

    fun pairs(items: List<Item>): List<Scored> {
        val out = ArrayList<Scored>()
        for (i in items.indices) for (j in i + 1 until items.size) {
            out += Scored(FaceDetector.similarity(items[i].template, items[j].template), items[i].person == items[j].person)
        }
        return out
    }
}

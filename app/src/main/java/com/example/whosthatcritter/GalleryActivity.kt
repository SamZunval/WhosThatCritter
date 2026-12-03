package com.example.whosthatcritter

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.example.whosthatcritter.databinding.ActivityGalleryBinding
import com.example.whosthatcritter.model.CritterModel
import com.example.whosthatcritter.viewmodel.CritterViewModel
import android.app.AlertDialog
import android.widget.TextView
class GalleryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGalleryBinding
    private lateinit var viewModel: CritterViewModel
    private var pageNum = 0
    private lateinit var crittersList: List<CritterModel>
    private lateinit var imageViews : List<ImageView>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGalleryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        imageViews = listOf(
            binding.imgAnimal1,
            binding.imgAnimal2,
            binding.imgAnimal3,
            binding.imgAnimal4,
            binding.imgAnimal5,
            binding.imgAnimal6,
            binding.imgAnimal7,
            binding.imgAnimal8,
            binding.imgAnimal9
        )

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //return
        binding.btnBack.setOnClickListener {
            finish()
        }

        viewModel = ViewModelProvider(this)[CritterViewModel::class.java]


        viewModel.allCritters.observe(this) { critters ->

            crittersList = critters
            binding.picturesSaved = critters.size
            binding.animalsIdentified = critters.map {it.animalName.trim().lowercase()}.distinct().size
            displayCritters()

        }
        viewModel.loadCritters()
    }

    fun rotateBitmap(source: Bitmap, angle: Float): Bitmap? {
        val matrix: Matrix = Matrix()
        matrix.postRotate(angle)
        return Bitmap.createBitmap(
            source, 0, 0, source.getWidth(), source.getHeight(), matrix, true
        )
    }

    fun displayCritters() {

        for ((index, i) in imageViews.withIndex())
        {
            i.setImageBitmap(null)

            i.setOnClickListener {

                val critterIndex = (pageNum * imageViews.size) + index

                if (critterIndex < crittersList.size) {
                    val critter = crittersList[critterIndex]

                    Log.d("GalleryActivity", "Animal: ${critter.animalName}")
                    Log.d("GalleryActivity", "Confidence: ${critter.confidence}")
                    Log.d("GalleryActivity", "Critter ID: ${critter.id}")
                    showCritter(critter)
                }
            }
        }
        val startIndex = pageNum * imageViews.size // Gets the 9 items we want based on page number
        var index = startIndex

        while (index < startIndex + 9 && index < crittersList.size) {

            val critter = crittersList[index]

            Log.d("GalleryActivity", "Animal: ${critter.animalName}")
            Log.d("GalleryActivity", "Confidence: ${critter.confidence}")

            val bitmap = decodeImage(critter.imageUri)

            imageViews[index - startIndex].setImageBitmap(
                rotateBitmap(bitmap, 90.0f)
            )

            index++
        }

        binding.btnNext.isEnabled = index < crittersList.size
        binding.btnPrevious.isEnabled = startIndex != 0
    }

    private fun decodeImage(imageString: String): Bitmap {

        val imageBytes = Base64.decode(imageString, Base64.DEFAULT)

        return BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
    }

    fun onNext(view: View) {
        if ((pageNum + 1) * imageViews.size < crittersList.size) {
            pageNum++
            Log.d("GalleryActivity", "Page number: $pageNum")
            displayCritters()
        }
    }

    fun onPrevious(view: View) {
        if ((pageNum -1 ) * imageViews.size < crittersList.size) {
            pageNum--
            Log.d("GalleryActivity", "Page number: $pageNum")
            displayCritters()
        }
    }

    fun showCritter(critter: CritterModel) {

        val dialogView = layoutInflater.inflate(R.layout.model_gallery, null)

        val imgCritter = dialogView.findViewById<ImageView>(R.id.imgCritter)
        val txtConfidence = dialogView.findViewById<TextView>(R.id.txtConfidence)
        val txtAnimalname = dialogView.findViewById<TextView>(R.id.txtAnimalName)


        val bitmap = decodeImage(critter.imageUri)

        imgCritter.setImageBitmap(rotateBitmap(bitmap, 90.0f))
        txtConfidence.text = "Confidence: ${critter.confidence}\nRarity: ${getRarity(critter.animalName)}"
        txtAnimalname.text = critter.animalName

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Close", null)
            .setNegativeButton("Delete") { dialog, which ->
                deleteCritter(critter)
            }
            .show()
    }

    fun deleteCritter(critter: CritterModel) {
        viewModel.delete(critter.id)
    }

    private fun getRarity(animalName: String): String {
        return when (animalName.trim().lowercase()) {
            "dog", "cat", "bird", "pet", "farm",
            "person", "baby", "herd" -> "Common"

            "bear", "cattle", "horse", "duck", "bull",
            "insect", "butterfly", "gerbil", "seal",
            "larva", "fishing", "reef", "swamp",
            "rodeo", "shell" -> "Uncommon"

            "penguin", "crocodile", "turtle",
            "shetland sheepdog", "dalmatian",
            "cairn terrier", "sphynx", "basset hound",
            "ragdoll", "pixie-bob", "pomacentridae",
            "dinosaur", "dragon" -> "Rare"

            else -> "Unknown"
        }
    }

}

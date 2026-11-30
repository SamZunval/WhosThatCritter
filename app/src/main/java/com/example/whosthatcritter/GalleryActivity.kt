package com.example.whosthatcritter

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.os.Bundle
import android.util.Base64
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.example.whosthatcritter.databinding.ActivityGalleryBinding
import com.example.whosthatcritter.viewmodel.CritterViewModel
class GalleryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGalleryBinding
    private lateinit var viewModel: CritterViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGalleryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val imageViews = listOf(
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

        viewModel.loadCritters()

        viewModel.allCritters.observe(this) { critters ->

            val crittersList = critters
            var counter = 0
            for (critter in crittersList) {
                Log.d("GalleryActivity", "Animal: ${critter.animalName}")
                Log.d("GalleryActivity", "Confidence: ${critter.confidence}")

                //Check to make sure it only does 9
                if (counter < imageViews.size) {

                    imageViews[counter].setImageBitmap(rotateBitmap(decodeImage(critter.imageUri), 90.0f))

                    counter++
                }
            }
            if (crittersList.size > imageViews.size) {
                binding.btnNext.isEnabled = true
            } else {
                binding.btnNext.isEnabled = false
            }
        }
    }


    fun rotateBitmap(source: Bitmap, angle: Float): Bitmap? {
        val matrix: Matrix = Matrix()
        matrix.postRotate(angle)
        return Bitmap.createBitmap(
            source, 0, 0, source.getWidth(), source.getHeight(), matrix, true
        )
    }

    private fun decodeImage(imageString: String): Bitmap {

        val imageBytes = Base64.decode(imageString, Base64.DEFAULT)

        return BitmapFactory.decodeByteArray(imageBytes,0, imageBytes.size)
    }
}

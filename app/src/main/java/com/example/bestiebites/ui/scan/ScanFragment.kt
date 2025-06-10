package com.example.bestiebites.ui.scan

import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.example.bestiebites.R
import com.facebook.shimmer.ShimmerFrameLayout
import io.noties.markwon.Markwon
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.File
import java.io.IOException


class ScanFragment : Fragment() {

    private lateinit var imageView: ImageView
    private lateinit var analyzeButton: Button
    private lateinit var galleryButton: Button
    private var photoUri: Uri? = null
    private var selectedImageUri: Uri? = null
    private lateinit var resultTextView: TextView
    private lateinit var loadingSpinner: ProgressBar

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
        if (success && photoUri != null) {
            selectedImageUri = photoUri
            imageView.setImageURI(photoUri)
            startImageAnalysis(photoUri!!)
        }
    }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            imageView.setImageURI(it)
            startImageAnalysis(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val root = inflater.inflate(R.layout.fragment_scan, container, false)



        resultTextView = root.findViewById(R.id.text_result)
        imageView = root.findViewById(R.id.image_preview)
        loadingSpinner = root.findViewById(R.id.progress_loading)

        val buttonPick = root.findViewById<Button>(R.id.button_pick_image)
        buttonPick.setOnClickListener {
            val photoFile = File(requireContext().cacheDir, "temp_photo.jpg")
            photoUri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.provider", photoFile)
            takePictureLauncher.launch(photoUri)
        }

        galleryButton = root.findViewById(R.id.button_pick_from_gallery)
        galleryButton.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        return root
    }

    private fun startImageAnalysis(uri: Uri) {
        resultTextView.visibility = View.GONE
        val shimmerContainer = view?.findViewById<ShimmerFrameLayout>(R.id.shimmer_container)
        val analyzingText = view?.findViewById<TextView>(R.id.text_analyzing)

        shimmerContainer?.visibility = View.VISIBLE
        shimmerContainer?.startShimmer()
        loadingSpinner.visibility = View.VISIBLE
        resultTextView.visibility = View.GONE

        analyzingText?.visibility = View.VISIBLE
        loadingSpinner.visibility = View.VISIBLE

        uploadImageToServer(uri) { result ->
            requireActivity().runOnUiThread {
                shimmerContainer?.stopShimmer()
                shimmerContainer?.visibility = View.GONE
                analyzingText?.visibility = View.GONE
                resultTextView.text = "🍱 Analysis: $result"
                resultTextView.visibility = View.VISIBLE
            }
        }
    }


    private fun uploadImageToServer(imageUri: Uri, onResult: (String) -> Unit) {
        val context = requireContext()
        val inputStream = context.contentResolver.openInputStream(imageUri)
        val bytes = inputStream?.readBytes()
        inputStream?.close()

        if (bytes == null) {
            onResult("Failed to read image.")
            return
        }

        val base64Image = Base64.encodeToString(bytes, Base64.NO_WRAP)

        val json = JSONObject().apply {
            put("imageBase64", base64Image)
            put("customPrompt", "Describe the meal and estimate calories, macros, and a short encouraging comment.")
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body = json.toString().toRequestBody(mediaType)

        val request = Request.Builder()
            .url("http://35.209.224.132:4000/analyze")
            .post(body)
            .build()

        requireActivity().runOnUiThread {
            loadingSpinner.visibility = View.VISIBLE
            resultTextView.visibility = View.GONE
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("Upload", "Failed: ${e.message}")
                onResult("Upload failed.")

                requireActivity().runOnUiThread {
                    loadingSpinner.visibility = View.GONE
                    Toast.makeText(requireContext(), "Upload failed.", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {

                val responseText = response.body?.string() ?: "No response"

                val result = try {
                    JSONObject(responseText).getString("result")
                } catch (e: Exception) {
                    responseText
                }

                val plainResult = result
                    .replace(Regex("\\*\\*(.*?)\\*\\*"), "$1")      // bold
                    .replace(Regex("\\*(.*?)\\*"), "$1")            // italic
                    .replace(Regex("`(.*?)`"), "$1")                // inline code
                    .replace(Regex("\\[(.*?)\\]\\(.*?\\)"), "$1")   // [text](link)
                    .replace(Regex("[-*] "), "• ")                  // unordered lists
                    .replace(Regex("\n{2,}"), "\n\n")               // clean up spacing

                val markwon = Markwon.create(requireContext()) //handle markdown formatting

                requireActivity().runOnUiThread {
                    loadingSpinner.visibility = View.GONE
                    resultTextView.text = plainResult
                    resultTextView.visibility = View.VISIBLE
                }
            }
        })
    }
}

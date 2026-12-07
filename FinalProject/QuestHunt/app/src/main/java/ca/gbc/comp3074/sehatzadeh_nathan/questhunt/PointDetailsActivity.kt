package ca.gbc.comp3074.sehatzadeh_nathan.questhunt

import android.os.Bundle
import android.location.Geocoder
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.content.Intent
import android.view.View
import android.net.Uri

class PointDetailsActivity : AppCompatActivity() {

    private val editPointLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        recreate()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_point_details)

        val txtLocationName =
            findViewById<TextView>(R.id.txtLocationName)
        val txtLocationDescription =
            findViewById<TextView>(R.id.txtLocationDescription)
        val txtChallenge =
            findViewById<TextView>(R.id.txtChallenge)
        val txtStatus =
            findViewById<TextView>(R.id.txtStatus)

        val btnComplete =
            findViewById<Button>(R.id.btnComplete)

        val btnBack =
            findViewById<Button>(R.id.btnBackToPoints)

        val btnEditPoint =
            findViewById<Button>(R.id.btnEditPoint)

        val btnDeletePoint =
            findViewById<Button>(R.id.btnDeletePoint)

        val btnViewMap = findViewById<Button>(R.id.btnViewMap)
        btnViewMap.isEnabled = false

        val btnSharePoint = findViewById<Button>(R.id.btnSharePoint)
        btnSharePoint.isEnabled = false

        val txtRating = findViewById<TextView>(R.id.txtRating)
        val btnRatePoint = findViewById<Button>(R.id.btnRatePoint)
        btnRatePoint.isEnabled = false

        val locationId = intent.getIntExtra("locationId", 0)
        val databasePointId = intent.getIntExtra("databasePointId", 0)

        val progressRepository = QuestRepository(this)
        val pointRepository = PointRepository(this)

        fun showRating(rating: Float) {
            txtRating.text = if (rating > 0f) {
                "Rating: ${rating.toInt()} / 5"
            } else {
                "Not Yet Rated"
            }
            btnRatePoint.text = if (rating > 0f) "Change Rating" else "Rate Point"
        }

        fun chooseRating(current: Float, save: (Int) -> Unit) {
            val row = android.widget.LinearLayout(this).apply {
                orientation = android.widget.LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER
                val padding = (12 * resources.displayMetrics.density).toInt()
                setPadding(padding, padding, padding, padding)
            }
            var selected = current.toInt().coerceIn(0, 5)
            val buttons = mutableListOf<androidx.appcompat.widget.AppCompatButton>()
            val dialog = androidx.appcompat.app.AlertDialog.Builder(this, R.style.RetroDialogTheme)
                .setTitle("Rate Point (1-5)")
                .setView(row)
                .setPositiveButton("Save") { _, _ ->
                    if (selected in 1..5) save(selected)
                }
                .setNegativeButton("Cancel", null)
                .create()

            fun refreshSelection() {
                buttons.forEachIndexed { index, button ->
                    val active = index + 1 == selected
                    button.backgroundTintList = android.content.res.ColorStateList.valueOf(
                        if (active) android.graphics.Color.WHITE else android.graphics.Color.BLACK
                    )
                    button.setTextColor(if (active) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                    val border = android.graphics.drawable.GradientDrawable().apply {
                        setColor(if (active) android.graphics.Color.WHITE else android.graphics.Color.BLACK)
                        setStroke((2 * resources.displayMetrics.density).toInt(), android.graphics.Color.WHITE)
                    }
                    button.backgroundTintList = null
                    button.background = border
                }
                dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)?.isEnabled = selected in 1..5
            }

            for (rating in 1..5) {
                val button = androidx.appcompat.widget.AppCompatButton(this).apply {
                    text = rating.toString()
                    typeface = androidx.core.content.res.ResourcesCompat.getFont(this@PointDetailsActivity, R.font.qager)
                    textSize = 20f
                    minWidth = 0
                    minimumWidth = 0
                    setPadding(0, 0, 0, 0)
                    layoutParams = android.widget.LinearLayout.LayoutParams(
                        0, (48 * resources.displayMetrics.density).toInt(), 1f
                    ).apply {
                        val margin = (3 * resources.displayMetrics.density).toInt()
                        setMargins(margin, 0, margin, 0)
                    }
                    setOnClickListener {
                        selected = rating
                        refreshSelection()
                    }
                }
                buttons.add(button)
                row.addView(button)
            }
            dialog.show()
            refreshSelection()
        }

        fun updateStatus(progressId: Int) {
            val completed = progressRepository.isChallengeCompleted(progressId)

            if (completed) {
                txtStatus.text = "Status: Completed!"
                btnComplete.text = "Completed"
                btnComplete.isEnabled = false
            } else {
                txtStatus.text = "Status: Not Completed"
                btnComplete.text = "Mark as Completed"
                btnComplete.isEnabled = true
            }
        }

        btnBack.setOnClickListener {
            finish()
        }

        if (databasePointId > 0) {
            btnComplete.isEnabled = false
            btnEditPoint.visibility = View.VISIBLE
            btnDeletePoint.visibility = View.VISIBLE

            btnEditPoint.setOnClickListener {
                val intent = Intent(this, AddPointActivity::class.java)
                intent.putExtra("pointId", databasePointId)
                editPointLauncher.launch(intent)
            }


            btnDeletePoint.setOnClickListener {
                androidx.appcompat.app.AlertDialog.Builder(this, R.style.RetroDialogTheme)
                    .setTitle("Delete Point")
                    .setMessage("Are you sure you want to delete this point? This cannot be undone.")
                    .setPositiveButton("Delete") { _, _ ->
                        lifecycleScope.launch {
                            val point = pointRepository.getPointById(databasePointId)

                            if (point != null) {
                                pointRepository.deletePoint(point)

                                Toast.makeText(
                                    this@PointDetailsActivity,
                                    "Point deleted successfully!",
                                    Toast.LENGTH_SHORT
                                ).show()

                                finish()
                            } else {
                                Toast.makeText(
                                    this@PointDetailsActivity,
                                    "Point not found",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }

            lifecycleScope.launch {
                val point = pointRepository.getPointById(databasePointId)

                if (point != null) {
                    txtLocationName.text = point.name
                    txtLocationDescription.text =
                        "Address: ${point.address}\n\nTags: ${point.tags.joinToString(", ")}"
                    txtChallenge.text = point.task
                    btnViewMap.isEnabled = true
                    btnSharePoint.isEnabled = true
                    btnSharePoint.setOnClickListener {
                        sharePoint(
                            txtLocationName.text.toString(),
                            txtLocationDescription.text.toString(),
                            txtChallenge.text.toString(),
                            txtRating.text.toString()
                        )
                    }
                    btnViewMap.setOnClickListener {
                        openMap(point.name, point.address, btnViewMap)
                    }

                    var currentRating = point.rating
                    showRating(currentRating)
                    btnRatePoint.isEnabled = true
                    btnRatePoint.setOnClickListener {
                        chooseRating(currentRating) { rating ->
                            btnRatePoint.isEnabled = false
                            lifecycleScope.launch {
                                val latest = pointRepository.getPointById(databasePointId)
                                if (latest != null) {
                                    pointRepository.updatePoint(latest.copy(rating = rating.toFloat()))
                                    currentRating = rating.toFloat()
                                    showRating(currentRating)
                                }
                                btnRatePoint.isEnabled = true
                            }
                        }
                    }

                    val progressId = databasePointId + 1000

                    updateStatus(progressId)

                    btnComplete.setOnClickListener {
                        progressRepository.completeChallenge(progressId)
                        updateStatus(progressId)

                        Toast.makeText(
                            this@PointDetailsActivity,
                            "Challenge completed!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    txtLocationName.text = "Point Not Found"
                    txtLocationDescription.text =
                        "This location is no longer available."
                    txtChallenge.text = "No challenge available."
                    txtStatus.text = "Status: Unavailable"
                    btnComplete.isEnabled = false
                }
            }
        } else {
            when (locationId) {
                1 -> {
                    txtLocationName.text = "City Park"
                    txtLocationDescription.text =
                        "Explore the park and discover its landmarks."
                    txtChallenge.text =
                        "Find a large tree and identify its species."
                }

                2 -> {
                    txtLocationName.text = "Museum"
                    txtLocationDescription.text =
                        "Discover interesting historical exhibits."
                    txtChallenge.text =
                        "Find an exhibit and record one interesting fact."
                }

                3 -> {
                    txtLocationName.text = "Library"
                    txtLocationDescription.text =
                        "Explore the library and its collection."
                    txtChallenge.text =
                        "Find a book about local history."
                }

                else -> {
                    txtLocationName.text = "Unknown Location"
                    txtLocationDescription.text =
                        "No location information available."
                    txtChallenge.text = "No challenge available."
                    txtStatus.text = "Status: Unavailable"
                    btnComplete.isEnabled = false
                }
            }

            if (locationId in 1..3) {
                val address = when (locationId) {
                    1 -> "High Park, Toronto, Ontario, Canada"
                    2 -> "Royal Ontario Museum, Toronto, Ontario, Canada"
                    else -> "Toronto Reference Library, Toronto, Ontario, Canada"
                }

                txtLocationDescription.append("\n\nAddress: $address")
                btnViewMap.isEnabled = true
                btnSharePoint.isEnabled = true
                btnSharePoint.setOnClickListener {
                    sharePoint(
                        txtLocationName.text.toString(),
                        txtLocationDescription.text.toString(),
                        txtChallenge.text.toString(),
                        txtRating.text.toString()
                    )
                }
                btnViewMap.setOnClickListener {
                    openMap(txtLocationName.text.toString(), address, btnViewMap)
                }

                var currentRating = progressRepository.getPointRating(locationId)
                showRating(currentRating)
                btnRatePoint.isEnabled = true
                btnRatePoint.setOnClickListener {
                    chooseRating(currentRating) { rating ->
                        currentRating = rating.toFloat()
                        progressRepository.setPointRating(locationId, currentRating)
                        showRating(currentRating)
                    }
                }

                updateStatus(locationId)

                btnComplete.setOnClickListener {
                    progressRepository.completeChallenge(locationId)
                    updateStatus(locationId)

                    Toast.makeText(
                        this,
                        "Challenge completed!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
    private fun sharePoint(
        name: String,
        description: String,
        task: String,
        rating: String
    ) {
        val subject = "Quest Hunt - $name"

        val message = """
            Quest Hunt - $name

            $description

            Challenge:
            $task

            $rating

            Shared from Quest Hunt
        """.trimIndent()

        val uri = Uri.parse(
            "mailto:?subject=${Uri.encode(subject)}&body=${Uri.encode(message)}"
        )

        val emailIntent = Intent(Intent.ACTION_SENDTO, uri)

        try {
            startActivity(emailIntent)
        } catch (_: android.content.ActivityNotFoundException) {
            Toast.makeText(
                this,
                "No email application available",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    @Suppress("DEPRECATION")
    private fun openMap(name: String, address: String, button: Button) {
        button.isEnabled = false
        button.text = "Finding Location..."

        lifecycleScope.launch {
            val result = try {
                withContext(Dispatchers.IO) {
                    if (Geocoder.isPresent()) {
                        Geocoder(this@PointDetailsActivity)
                            .getFromLocationName(address, 1)
                            ?.firstOrNull()
                    } else {
                        null
                    }
                }
            } catch (_: IOException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            } catch (_: SecurityException) {
                null
            }

            button.isEnabled = true
            button.text = "View Map"

            if (result == null || !result.hasLatitude() || !result.hasLongitude()) {
                Toast.makeText(
                    this@PointDetailsActivity,
                    "Location not found. Check the address and internet connection.",
                    Toast.LENGTH_LONG
                ).show()
                return@launch
            }

            val mapIntent = Intent(this@PointDetailsActivity, MapActivity::class.java)
            mapIntent.putExtra("POINT_NAME", name)
            mapIntent.putExtra("LATITUDE", result.latitude)
            mapIntent.putExtra("LONGITUDE", result.longitude)
            startActivity(mapIntent)
        }
    }
}

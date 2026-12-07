package ca.gbc.comp3074.sehatzadeh_nathan.questhunt

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private var googleMap: GoogleMap? = null
    private lateinit var destination: LatLng
    private lateinit var pointName: String

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) {
            enableCurrentLocation()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        pointName = intent.getStringExtra("POINT_NAME") ?: "Location"

        val latitude = intent.getDoubleExtra("LATITUDE", Double.NaN)
        val longitude = intent.getDoubleExtra("LONGITUDE", Double.NaN)

        if (!latitude.isFinite() || !longitude.isFinite() ||
            latitude !in -90.0..90.0 ||
            longitude !in -180.0..180.0
        ) {
            Toast.makeText(
                this,
                "Location coordinates unavailable",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        destination = LatLng(latitude, longitude)

        findViewById<TextView>(R.id.txtMapTitle).text = pointName

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment

        mapFragment.getMapAsync(this)

        findViewById<Button>(R.id.btnDirections).setOnClickListener {
            openDirections()
        }

        findViewById<Button>(R.id.btnBackToDetails).setOnClickListener {
            finish()
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        map.addMarker(
            MarkerOptions()
                .position(destination)
                .title(pointName)
        )

        map.moveCamera(
            CameraUpdateFactory.newLatLngZoom(destination, 16f)
        )

        map.uiSettings.isZoomControlsEnabled = true
        map.uiSettings.isCompassEnabled = true

        if (hasLocationPermission()) {
            enableCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun enableCurrentLocation() {
        if (hasLocationPermission()) {
            try {
                googleMap?.isMyLocationEnabled = true
                googleMap?.uiSettings?.isMyLocationButtonEnabled = true
            } catch (_: SecurityException) {
                Toast.makeText(
                    this,
                    "Location permission unavailable",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun openDirections() {
        val uri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1" +
                    "&destination=${destination.latitude},${destination.longitude}" +
                    "&travelmode=walking"
        )

        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: android.content.ActivityNotFoundException) {
            Toast.makeText(
                this,
                "No navigation application available",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

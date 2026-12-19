package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.LocationManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.IslamicLibraryCatalog
import com.example.data.model.AppPreferences
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldText
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.SapphireBottom
import com.example.ui.theme.SapphireTop
import com.example.utils.PrayerCalculator
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaScreen(
    preferences: AppPreferences,
    onUpdateGpsLocation: (String, Double, Double) -> Unit,
    onOpenCityPicker: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val extras = LocalSakinahColors.current

    val city = IslamicLibraryCatalog.cityById(preferences.selectedCityId)
    val lat = preferences.customLat ?: city.latitude
    val lon = preferences.customLon ?: city.longitude
    val cityName = preferences.customCityName ?: city.name

    val qiblaBearing = remember(lat, lon) { PrayerCalculator.calculateQiblaBearing(lat, lon) }
    val distanceKm = remember(lat, lon) { PrayerCalculator.distanceToKaabaKm(lat, lon) }

    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }
    var locationMessage by remember { mutableStateOf<String?>(null) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            try {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                val loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                if (loc != null) {
                    onUpdateGpsLocation("GPS Location", loc.latitude, loc.longitude)
                    locationMessage = "Updated using device GPS"
                } else {
                    locationMessage = "GPS signal unavailable — using $cityName"
                }
            } catch (_: SecurityException) {
                locationMessage = "Location unavailable"
            }
        } else {
            locationMessage = "Using selected city: $cityName"
        }
    }

    // Real hardware compass sensor listener
    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotationSensor == null && (accelSensor == null || magSensor == null)) {
            sensorAvailable = false
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        deviceAzimuth = (deg + 360f) % 360f
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                            deviceAzimuth = (deg + 360f) % 360f
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val rawAngle = (qiblaBearing.toFloat() - deviceAzimuth + 360f) % 360f
    val diffFromTop = minOf(rawAngle, 360f - rawAngle)
    val isAligned = sensorAvailable && diffFromTop <= 6f

    val animatedDialRotation by animateFloatAsState(
        targetValue = -deviceAzimuth,
        animationSpec = spring(stiffness = 180f),
        label = "compass_dial"
    )
    val animatedNeedleRotation by animateFloatAsState(
        targetValue = qiblaBearing.toFloat() - deviceAzimuth,
        animationSpec = spring(stiffness = 180f),
        label = "qibla_needle"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(SapphireTop, SapphireBottom, MaterialTheme.colorScheme.background)
                )
            )
            .padding(
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 20.dp,
                start = 16.dp,
                end = 16.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("qibla_back")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = "Qibla Compass",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            IconButton(onClick = onOpenCityPicker) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = "Select city",
                    tint = GoldText
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Alignment Status Pill
        Surface(
            shape = RoundedCornerShape(50),
            color = if (isAligned) EmeraldBright.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f),
            border = BorderStroke(1.dp, if (isAligned) EmeraldBright else GoldPrimary.copy(alpha = 0.35f))
        ) {
            Text(
                text = when {
                    isAligned -> "Aligned with Kaaba ✓"
                    !sensorAvailable -> "Static Qibla Bearing: ${qiblaBearing.toInt()}° from North"
                    else -> "Rotate phone until needle points up"
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (isAligned) Color(0xFFA7F5D4) else GoldText,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Compass Dial
        Box(
            modifier = Modifier.size(280.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(animatedDialRotation)
            ) {
                val radius = size.minDimension * 0.46f
                val cx = size.width / 2f
                val cy = size.height / 2f

                drawCircle(
                    color = Color.White.copy(alpha = 0.05f),
                    radius = radius
                )
                drawCircle(
                    color = if (isAligned) EmeraldBright else GoldPrimary.copy(alpha = 0.45f),
                    radius = radius,
                    style = Stroke(width = 3.dp.toPx())
                )

                for (deg in 0 until 360 step 10) {
                    val rad = Math.toRadians((deg - 90).toDouble())
                    val isMajor = deg % 90 == 0
                    val isMid = deg % 30 == 0
                    val innerR = when {
                        isMajor -> radius - 18.dp.toPx()
                        isMid -> radius - 12.dp.toPx()
                        else -> radius - 6.dp.toPx()
                    }
                    drawLine(
                        color = if (deg == 0) GoldPrimary else Color.White.copy(alpha = if (isMajor) 0.85f else 0.35f),
                        start = Offset(cx + innerR * cos(rad).toFloat(), cy + innerR * sin(rad).toFloat()),
                        end = Offset(cx + radius * cos(rad).toFloat(), cy + radius * sin(rad).toFloat()),
                        strokeWidth = if (isMajor) 3f else 1.5f
                    )
                }
            }

            // Cardinal Labels on rotating container
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(animatedDialRotation)
                    .padding(30.dp)
            ) {
                Text("N", color = GoldText, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopCenter))
                Text("S", color = Color.White.copy(alpha = 0.7f), modifier = Modifier.align(Alignment.BottomCenter))
                Text("E", color = Color.White.copy(alpha = 0.7f), modifier = Modifier.align(Alignment.CenterEnd))
                Text("W", color = Color.White.copy(alpha = 0.7f), modifier = Modifier.align(Alignment.CenterStart))
            }

            // Golden Qibla Pointer Needle
            Canvas(
                modifier = Modifier
                    .size(210.dp)
                    .rotate(animatedNeedleRotation)
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val tipY = 14.dp.toPx()
                val path = Path().apply {
                    moveTo(cx, tipY)
                    lineTo(cx - 12.dp.toPx(), cy)
                    lineTo(cx + 12.dp.toPx(), cy)
                    close()
                }
                drawPath(path, color = if (isAligned) EmeraldBright else GoldPrimary)
                drawCircle(
                    color = GoldText,
                    radius = 7.dp.toPx(),
                    center = Offset(cx, tipY + 2.dp.toPx())
                )
            }

            Surface(
                shape = CircleShape,
                color = SapphireBottom,
                border = BorderStroke(2.dp, GoldPrimary),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${qiblaBearing.toInt()}°",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Info Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extras.cardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Location",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = cityName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Distance to Kaaba",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$distanceKm km",
                            style = MaterialTheme.typography.titleMedium,
                            color = extras.gold
                        )
                    }
                }
                if (locationMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = locationMessage.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.emerald
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                                val loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                                    ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                                if (loc != null) {
                                    onUpdateGpsLocation("GPS Location", loc.latitude, loc.longitude)
                                    locationMessage = "Updated using device GPS"
                                } else {
                                    locationMessage = "GPS signal unavailable — using $cityName"
                                }
                            } else {
                                locationLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extras.gold,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("qibla_gps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Use GPS")
                    }
                    Surface(
                        onClick = onOpenCityPicker,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "City",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

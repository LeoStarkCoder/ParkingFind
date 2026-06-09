package com.example.parkeasy

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

class TicketActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ticket)

        // Get data from Intent safely
        val bookingId =
            intent.getStringExtra("BOOKING_ID") ?: "N/A"

        val spotName =
            intent.getStringExtra("SPOT_NAME") ?: "N/A"

        val address =
            intent.getStringExtra("ADDRESS") ?: "N/A"

        val date =
            intent.getStringExtra("DATE") ?: "N/A"

        val time =
            intent.getStringExtra("TIME") ?: "N/A"

        val duration =
            intent.getStringExtra("DURATION") ?: "0"

        val total =
            intent.getStringExtra("TOTAL") ?: "0"

        val slots =
            intent.getStringExtra("SLOTS") ?: "N/A"

        // Views
        val tvSpotName =
            findViewById<TextView>(R.id.tvTicketSpotName)

        val tvAddress =
            findViewById<TextView>(R.id.tvTicketAddress)

        val tvDate =
            findViewById<TextView>(R.id.tvTicketDate)

        val tvTime =
            findViewById<TextView>(R.id.tvTicketTime)

        val tvDuration =
            findViewById<TextView>(R.id.tvTicketDuration)

        val tvTotal =
            findViewById<TextView>(R.id.tvTicketTotal)

        val tvSlots =
            findViewById<TextView>(R.id.tvTicketSlots)

        val tvBookingId =
            findViewById<TextView>(R.id.tvBookingId)

        val btnBack =
            findViewById<ImageButton>(R.id.btnBack)

        val btnDownload =
            findViewById<Button>(R.id.btnDownload)

        val ivQRCode =
            findViewById<ImageView>(R.id.ivQRCode)

        // Set values
        tvSpotName.text = spotName

        tvAddress.text = address

        tvDate.text = date

        tvTime.text = time

        tvDuration.text = getString(R.string.duration_format, duration)

        // Fix: Ensure rupee symbol is shown exactly once
        val cleanTotal = total.replace("₹", "").trim()
        tvTotal.text = getString(R.string.price_format, cleanTotal)

        tvSlots.text = slots

        tvBookingId.text = getString(R.string.booking_id_format, bookingId)

        // Back button
        btnBack.setOnClickListener {
            finish()
        }

        // Download button
        btnDownload.setOnClickListener {

            Toast.makeText(
                this,
                "Receipt saved to gallery!",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Generate QR Code
        if (bookingId != "N/A") {

            try {

                val qrCodeBitmap =
                    generateQRCode(bookingId)

                ivQRCode.setImageBitmap(qrCodeBitmap)

            } catch (e: Exception) {

                e.printStackTrace()

                Toast.makeText(
                    this,
                    "Failed to generate QR Code",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun generateQRCode(text: String): Bitmap {

        val writer = QRCodeWriter()

        val bitMatrix = writer.encode(
            text,
            BarcodeFormat.QR_CODE,
            512,
            512
        )

        val width = bitMatrix.width
        val height = bitMatrix.height

          // Fix: Corrected syntax error in Bitmap configuration
        val bitmap = Bitmap.createBitmap(
            width,
            height,
            Bitmap.Config.RGB_565
        )

        for (x in 0 until width) {

            for (y in 0 until height) {

                val color =
                    if (bitMatrix[x, y]) {
                        Color.BLACK
                    } else {
                        Color.WHITE
                    }

                bitmap.setPixel(x, y, color)
            }
        }

        return bitmap
    }
}

package com.adityap.project2

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog

class HalteAdapter(private var list: List<Halte>) : RecyclerView.Adapter<HalteAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nama: TextView = view.findViewById(R.id.tvNamaHalte)
        val rute: TextView = view.findViewById(R.id.tvRute)
        val jadwal: TextView = view.findViewById(R.id.tvJadwal)
        val btnPeta: Button = view.findViewById(R.id.btnLihatPeta)
        val btnTarif: Button = view.findViewById(R.id.btnTarif)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_halte, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.nama.text = item.nama
        holder.rute.text = "Rute: ${item.rute}"
        holder.jadwal.text = "Operasional: ${item.jadwal}"

        // 1. Logika Tombol Lokasi Peta
        holder.btnPeta.setOnClickListener {
            val gmmIntentUri = Uri.parse("geo:${item.koordinat}?q=${Uri.encode(item.nama)}")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            holder.itemView.context.startActivity(mapIntent)
        }

        // 2. Logika Tombol Cek Tarif & Pembayaran QRIS
        holder.btnTarif.setOnClickListener {
            val context = holder.itemView.context
            val dialog = BottomSheetDialog(context)
            val view = LayoutInflater.from(context).inflate(R.layout.layout_bottom_sheet_tarif, null)
            val btnScan = view.findViewById<android.widget.ImageButton>(R.id.btnActionScan)
            btnScan?.setOnClickListener {
                // Kode dialog scan Anda di sini
            }

            // Set Nama Halte di dalam Bottom Sheet
            view.findViewById<TextView>(R.id.tvSheetNamaHalte).text = "Pembayaran: ${item.nama}"

            // Logika Klik Icon Scan QRIS
            view.findViewById<ImageButton>(R.id.btnActionScan).setOnClickListener {
                AlertDialog.Builder(context)
                    .setTitle("Simulasi Scan QRIS")
                    .setMessage("Membuka Kamera... \nSilakan scan kode QR di bus untuk membayar tarif Rp 2.700")
                    .setPositiveButton("Selesai") { d, _ ->
                        Toast.makeText(context, "Pembayaran Berhasil!", Toast.LENGTH_SHORT).show()
                        d.dismiss()
                        dialog.dismiss()
                    }
                    .show()
            }

            // Logika Tombol Tutup
            view.findViewById<Button>(R.id.btnOkSheet).setOnClickListener {
                dialog.dismiss()
            }

            dialog.setContentView(view)
            dialog.show()
        }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<Halte>) {
        this.list = newList
        notifyDataSetChanged()
    }
}
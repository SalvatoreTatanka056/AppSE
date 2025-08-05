package com.example.appse

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.appse.R
import com.example.appse.NumeroGiocato

class NumeriAdapter(private var numeriList: List<NumeroGiocato>) :
    RecyclerView.Adapter<NumeriAdapter.NumeroViewHolder>() {

    class NumeroViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNum1: TextView = itemView.findViewById(R.id.tvNum1)
        val tvNum2: TextView = itemView.findViewById(R.id.tvNum2)
        val tvNum3: TextView = itemView.findViewById(R.id.tvNum3)
        val tvNum4: TextView = itemView.findViewById(R.id.tvNum4)
        val tvNum5: TextView = itemView.findViewById(R.id.tvNum5)
        val tvNum6: TextView = itemView.findViewById(R.id.tvNum6)
        val tvJolly: TextView = itemView.findViewById(R.id.tvJolly)
        val tvStar: TextView = itemView.findViewById(R.id.tvStar)
        val tvTipoVincita: TextView = itemView.findViewById(R.id.tvTipoVincita)

        // Store all number TextViews in a list for easier access
        val numberTextViews: List<TextView> by lazy {
            listOf(tvNum1, tvNum2, tvNum3, tvNum4, tvNum5, tvNum6, tvJolly, tvStar, tvTipoVincita)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NumeroViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_numero_giocato, parent, false)
        return NumeroViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: NumeroViewHolder, position: Int) {
        val currentNumero = numeriList[position]

        holder.tvNum1.text = currentNumero.num1
        holder.tvNum2.text = currentNumero.num2
        holder.tvNum3.text = currentNumero.num3
        holder.tvNum4.text = currentNumero.num4
        holder.tvNum5.text = currentNumero.num5
        holder.tvNum6.text = currentNumero.num6
        holder.tvJolly.text = currentNumero.jolly
        holder.tvStar.text = currentNumero.star
        holder.tvTipoVincita.text = currentNumero.valoreVincita

        // Apply colors based on the 'colori' list
        // Ensure that the 'colori' list has enough elements for all TextViews you are coloring
        for (i in holder.numberTextViews.indices) {
            if (i < currentNumero.colori.size) { // Prevent IndexOutOfBoundsException
                holder.numberTextViews[i].setBackgroundResource(currentNumero.colori[i])
            }
        }

        // Specifically set text color for Jolly/Star if needed (e.g., white text on colored background)
        // If a color is applied, change text color for better contrast
        if (currentNumero.colori[6] != android.R.color.transparent) {
            holder.tvJolly.setTextColor(holder.itemView.context.resources.getColor(android.R.color.white, null))
        } else {
            holder.tvJolly.setTextColor(holder.itemView.context.resources.getColor(android.R.color.black, null))
        }

        if (currentNumero.colori[7] != android.R.color.transparent) {
            holder.tvStar.setTextColor(holder.itemView.context.resources.getColor(android.R.color.white, null))
        } else {
            holder.tvStar.setTextColor(holder.itemView.context.resources.getColor(android.R.color.black, null))
        }
    }

    override fun getItemCount() = numeriList.size

    fun updateData(newNumeriList: List<NumeroGiocato>) {
        numeriList = newNumeriList
        notifyDataSetChanged() // Notifies the RecyclerView that the data has changed
    }
}
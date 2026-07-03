package com.example.comunigo.ui.maps

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.comunigo.data.model.RouteEntity
import com.example.comunigo3.R

class RouteAdapter(
    private var routes: List<RouteEntity>,
    private val onItemClick: (RouteEntity) -> Unit
) : RecyclerView.Adapter<RouteAdapter.RouteViewHolder>() {

    class RouteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivRouteIcon)
        val tvName: TextView = view.findViewById(R.id.tvRouteName)
        val tvDetails: TextView = view.findViewById(R.id.tvRouteDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RouteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_route, parent, false)
        return RouteViewHolder(view)
    }

    override fun onBindViewHolder(holder: RouteViewHolder, position: Int) {
        val route = routes[position]
        holder.tvName.text = route.metadata.name

        when (route.metadata.type) {
            "location" -> {
                holder.ivIcon.setImageResource(android.R.drawable.ic_menu_mylocation)
                holder.tvDetails.text = "Ubicación Guardada"
            }
            "manual_route" -> {
                holder.ivIcon.setImageResource(android.R.drawable.ic_menu_edit)
                holder.tvDetails.text = "Ruta Manual - ${route.metadata.distance_meters.toInt()}m"
            }
            else -> {
                // track
                holder.ivIcon.setImageResource(android.R.drawable.ic_menu_directions)
                holder.tvDetails.text = "Ruta Rastreada - ${route.metadata.distance_meters.toInt()}m"
            }
        }

        holder.itemView.setOnClickListener {
            onItemClick(route)
        }
    }

    override fun getItemCount() = routes.size

    fun updateData(newRoutes: List<RouteEntity>) {
        this.routes = newRoutes
        notifyDataSetChanged()
    }
}

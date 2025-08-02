package com.lachi.apuestas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class PartidoAdapter extends RecyclerView.Adapter<PartidoAdapter.PartidoViewHolder> {

    private final List<Event> eventos;

    public PartidoAdapter(List<Event> eventos) {
        this.eventos = eventos;
    }

    @NonNull
    @Override
    public PartidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_partido, parent, false);
        return new PartidoViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PartidoViewHolder holder, int position) {
        Event evento = eventos.get(position);

        holder.tvEquipos.setText(evento.getHome_team() + " vs " + evento.getAway_team());

        try {
            // Parse ISO 8601
            SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());
            isoFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = isoFormat.parse(evento.getCommence_time());

            // Output en español
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd 'de' MMMM 'de' yyyy - HH:mm 'hrs'", new Locale("es", "MX"));
            String fechaFormateada = outputFormat.format(date);

            holder.tvFecha.setText(fechaFormateada);
        } catch (Exception e) {
            holder.tvFecha.setText(evento.getCommence_time());
        }
    }


    @Override
    public int getItemCount() {
        return eventos.size();
    }

    public static class PartidoViewHolder extends RecyclerView.ViewHolder {
        TextView tvEquipos, tvFecha;


        public PartidoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEquipos = itemView.findViewById(R.id.tvEquipos);
            tvFecha = itemView.findViewById(R.id.tvFecha);
        }
    }
}


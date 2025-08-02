package com.lachi.apuestas;

import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.content.Intent;
import android.util.Log;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String API_KEY = "527689d55e4a9b19a3213573cffee64e";

    private FrameLayout standard_bottom_sheet;
    private BottomSheetBehavior bottomSheetBehavior;
    private Button bottomsheet_button;
    private Button btnPartidos;

    private VideoView videoView;
    private RecyclerView recyclerView;
    private List<VideoItem> videoList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        bottomsheet_button = findViewById(R.id.bottomsheet_button);
        standard_bottom_sheet = findViewById(R.id.standard_bottom_sheet);
        bottomSheetBehavior = BottomSheetBehavior.from(standard_bottom_sheet);

        videoView = findViewById(R.id.videoViewMain);
        recyclerView = findViewById(R.id.recyclerVideos);
        btnPartidos = findViewById(R.id.btnPartidos);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Video principal al iniciar
        playVideo(R.raw.video_3r);


        // Configura BottomSheet
        bottomsheet_button.setOnClickListener(v -> {
            if (bottomSheetBehavior.getState() != BottomSheetBehavior.STATE_EXPANDED) {
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            } else {
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
            }
        });

        btnPartidos.setOnClickListener(v -> {
            Dialog dialog = new Dialog(MainActivity.this);
            dialog.setContentView(R.layout.dialog_partidos);
            dialog.setCancelable(true);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

            RecyclerView rv = dialog.findViewById(R.id.rvPartidos);
            rv.setLayoutManager(new LinearLayoutManager(MainActivity.this));

            // Llama al método para llenar los datos
            consumirEventosFifa(rv, dialog);

            dialog.show();
        });

        setupRecyclerView();
    }

    private void setupRecyclerView() {
        videoList = new ArrayList<>();
        videoList.add(new VideoItem(R.raw.video, R.drawable.img));
        videoList.add(new VideoItem(R.raw.video_2, R.drawable.img_1));
        videoList.add(new VideoItem(R.raw.video_3r, R.drawable.img_2));
        videoList.add(new VideoItem(R.raw.video_4, R.drawable.img_3));
        videoList.add(new VideoItem(R.raw.video_5, R.drawable.img_4));
        videoList.add(new VideoItem(R.raw.video_6, R.drawable.img_5));
        videoList.add(new VideoItem(R.raw.video_7, R.drawable.img_6));
        videoList.add(new VideoItem(R.raw.video_8, R.drawable.img_7));

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );

        VideoAdapter adapter = new VideoAdapter(videoList, this, this::playVideo);
        recyclerView.setAdapter(adapter);
    }

    private void playVideo(int resId) {
        String path = "android.resource://" + getPackageName() + "/" + resId;
        Uri uriVideo = Uri.parse(path);
        videoView.setVideoURI(uriVideo);

        MediaController mediaController = new MediaController(MainActivity.this);
        mediaController.setAnchorView(videoView);
        videoView.setMediaController(mediaController);

        videoView.setOnPreparedListener(MediaPlayer::start);
        videoView.setOnCompletionListener(mp -> {
            // Puedes agregar algo cuando termine el video
        });

        videoView.start();
    }



    private void consumirEventosFifa(RecyclerView recyclerView, Dialog dialog) {
        OddsApiService apiService = ApiClient.getApiService();
        Call<List<Event>> call = apiService.getFifaClubWorldCupEvents(API_KEY, "iso");

        call.enqueue(new Callback<List<Event>>() {
            @Override
            public void onResponse(Call<List<Event>> call, Response<List<Event>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Event> eventos = response.body();

                    // 🔍 Agrega este log para depurar los datos
                    for (Event evento : eventos) {
                        Log.d("FIFA_EVENT", "→ " + evento.getHome_team() + " vs " + evento.getAway_team());
                    }

                    PartidoAdapter adapter = new PartidoAdapter(eventos);
                    recyclerView.setAdapter(adapter);

                } else {
                    Toast.makeText(MainActivity.this, "Error en la API", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<List<Event>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Fallo al conectar con la API", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });
    }

}

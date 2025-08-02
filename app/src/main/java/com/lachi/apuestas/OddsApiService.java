package com.lachi.apuestas;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface OddsApiService {

    // Endpoint para obtener todos los deportes disponibles
    @GET("sports")
    Call<List<Sport>> getSports(@Query("apiKey") String apiKey);

    @GET("sports/soccer_fifa_club_world_cup/events")
    Call<List<Event>> getFifaClubWorldCupEvents(
            @Query("apiKey") String apiKey,
            @Query("dateFormat") String dateFormat
    );
}


































































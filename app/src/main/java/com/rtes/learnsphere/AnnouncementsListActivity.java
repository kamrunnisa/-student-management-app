 package com.rtes.learnsphere;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnnouncementsListActivity extends AppCompatActivity {

    private ListView listView;
    private ArrayAdapter<String> adapter;
    private List<String> items;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_announcements_list);

        api = ApiClient.getClient(getApplicationContext()).create(ApiService.class);
        listView = findViewById(R.id.listViewAnnouncements);
        items = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        listView.setAdapter(adapter);

        loadAnnouncements();
    }

    private void loadAnnouncements() {
        api.listAnnouncements().enqueue(new Callback<AnnouncementsListResponse>() {
            @Override public void onResponse(Call<AnnouncementsListResponse> call, Response<AnnouncementsListResponse> response) {
                AnnouncementsListResponse res = response.body();
                if (response.isSuccessful() && res != null && res.ok && res.announcements != null) {
                    items.clear();
                    for (AnnouncementItem a : res.announcements) {
                        items.add(a.title + "\n" + a.content);
                    }
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(AnnouncementsListActivity.this, "Failed to load announcements", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<AnnouncementsListResponse> call, Throwable t) {
                Toast.makeText(AnnouncementsListActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}






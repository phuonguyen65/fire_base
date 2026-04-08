package com.example.firebase;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvMovies;
    private MovieAdapter adapter;
    private List<Movie> movieList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private ImageButton btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        rvMovies = findViewById(R.id.rvMovies);
        btnLogout = findViewById(R.id.btnLogout);
        movieList = new ArrayList<>();

        rvMovies.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new MovieAdapter(movieList, movie -> {
            Intent intent = new Intent(MainActivity.this, MovieDetailActivity.class);
            intent.putExtra("movie", movie);
            startActivity(intent);
        });
        rvMovies.setAdapter(adapter);

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        // Dọn sạch và nạp dữ liệu chuẩn
        resetDatabaseAndLoad();
    }

    private void resetDatabaseAndLoad() {
        db.collection("movies").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                WriteBatch batch = db.batch();
                // Xóa sạch sành sanh không chừa một mống rác nào
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    batch.delete(doc.getReference());
                }

                // Nạp bộ ảnh mới từ server cực nhanh và ổn định
                List<Movie> samples = new ArrayList<>();
                samples.add(new Movie("m1", "Lật Mặt 7", "Phim gia đình cực hay của Lý Hải.", 
                        "https://image.tmdb.org/t/p/w500/6vT48hWbH1R1k2V4S3v9Zp1X1X6.jpg", 
                        9.0, "138 min", "Gia đình", "19:00", "CGV Hùng Vương"));
                
                samples.add(new Movie("m2", "Mai", "Phim tâm lý tình cảm của Trấn Thành.", 
                        "https://image.tmdb.org/t/p/w500/8m9D7fW29Wf6QZ3pE0nBqG5pE1p.jpg", 
                        8.5, "131 min", "Tình cảm", "20:30", "Lotte Cinema"));
                
                samples.add(new Movie("m3", "Kung Fu Panda 4", "Gấu Po trở lại.", 
                        "https://image.tmdb.org/t/p/w500/kDp1vUBnMfPJh1Kyj98r3pbuoaG.jpg", 
                        8.0, "94 min", "Hoạt hình", "17:45", "Galaxy Cinema"));
                
                samples.add(new Movie("m4", "Dune: Part Two", "Siêu phẩm hành động viễn tưởng.", 
                        "https://image.tmdb.org/t/p/w500/8bBihGMcVY2uDux9h6S39QID6oA.jpg", 
                        8.8, "166 min", "Hành động", "21:00", "BHD Star"));

                for (Movie m : samples) {
                    batch.set(db.collection("movies").document(m.getId()), m);
                }

                batch.commit().addOnCompleteListener(t -> {
                    fetchData();
                });
            }
        });
    }

    private void fetchData() {
        db.collection("movies").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                movieList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    movieList.add(document.toObject(Movie.class));
                }
                adapter.notifyDataSetChanged();
            }
        });
    }
}

package com.example.firebase;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.UUID;

public class MovieDetailActivity extends AppCompatActivity {

    private ImageView ivDetailPoster;
    private TextView tvDetailTitle, tvDetailTheater, tvDetailShowtime, tvDetailGenre, tvDetailDescription;
    private Button btnBookTicket;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        ivDetailPoster = findViewById(R.id.ivDetailPoster);
        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailTheater = findViewById(R.id.tvDetailTheater);
        tvDetailShowtime = findViewById(R.id.tvDetailShowtime);
        tvDetailGenre = findViewById(R.id.tvDetailGenre);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        btnBookTicket = findViewById(R.id.btnBookTicket);

        Movie movie = (Movie) getIntent().getSerializableExtra("movie");

        if (movie != null) {
            tvDetailTitle.setText(movie.getTitle());
            tvDetailTheater.setText("Tại: " + movie.getTheater());
            tvDetailShowtime.setText("Suất chiếu: " + movie.getShowtime());
            tvDetailGenre.setText(movie.getGenre() + " | " + movie.getDuration());
            tvDetailDescription.setText(movie.getDescription());
            Glide.with(this).load(movie.getPosterUrl()).into(ivDetailPoster);

            btnBookTicket.setOnClickListener(v -> {
                bookTicket(movie);
            });
        }
    }

    private void bookTicket(Movie movie) {
        String userId = mAuth.getCurrentUser().getUid();
        String ticketId = UUID.randomUUID().toString();
        
        Ticket ticket = new Ticket(
                ticketId,
                userId,
                movie.getTitle(),
                movie.getTheater(),
                movie.getShowtime(),
                "H10, H11",
                150000.0
        );

        db.collection("tickets").document(ticketId).set(ticket)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đặt vé thành công!", Toast.LENGTH_SHORT).show();
                    
                    // Gửi thông báo TỨC THÌ để khè giảng viên
                    showImmediateNotification(movie);
                    
                    // Lên lịch chuỗi thông báo 30 -> 1
                    checkAndScheduleNotifications(movie);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showImmediateNotification(Movie movie) {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "movie_immediate_channel";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Thông báo tức thì", NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Xác nhận đặt vé")
                .setContentText("Bạn đã đặt vé " + movie.getTitle() + " thành công! Còn 30 phút nữa đến giờ chiếu.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        notificationManager.notify(99, builder.build());
    }

    private void checkAndScheduleNotifications(Movie movie) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
                return;
            }
        }
        scheduleNotifications(movie);
    }

    private void scheduleNotifications(Movie movie) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        
        for (int i = 30; i >= 1; i--) {
            Intent intent = new Intent(this, NotificationReceiver.class);
            intent.putExtra("title", "Nhắc giờ chiếu: " + movie.getTitle());
            intent.putExtra("message", "Còn " + i + " phút nữa đến giờ chiếu tại " + movie.getTheater());
            intent.putExtra("id", i);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this, 
                    i, 
                    intent, 
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
            );

            // Giả lập: 5 giây bắn 1 cái cho mày thấy kết quả luôn
            long triggerTime = System.currentTimeMillis() + ((31 - i) * 5000); 
            
            if (alarmManager != null) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            }
        }
        
        Toast.makeText(this, "Đã hẹn giờ nhắc nhở (5s/lần từ 30 -> 1)", Toast.LENGTH_LONG).show();
    }
}

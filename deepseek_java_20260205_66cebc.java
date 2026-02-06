// App con temporizador visual
public class TimerActivity extends AppCompatActivity {
    private Chronometer chronometer;
    private boolean isWaiting = false;
    private long delayMillis = 2000; // 2 segundos
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timer);
        
        chronometer = findViewById(R.id.chronometer);
        Button startBtn = findViewById(R.id.startBtn);
        
        startBtn.setOnClickListener(v -> {
            if (!isWaiting) {
                isWaiting = true;
                chronometer.setBase(SystemClock.elapsedRealtime());
                chronometer.start();
                startBtn.setText("Esperando...");
                startBtn.setEnabled(false);
                
                new Handler().postDelayed(() -> {
                    isWaiting = false;
                    chronometer.stop();
                    startBtn.setText("Puedes hacer scroll");
                    startBtn.setEnabled(true);
                    vibrate();
                }, delayMillis);
            }
        });
    }
    
    private void vibrate() {
        Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (v != null && v.hasVibrator()) {
            v.vibrate(200);
        }
    }
}
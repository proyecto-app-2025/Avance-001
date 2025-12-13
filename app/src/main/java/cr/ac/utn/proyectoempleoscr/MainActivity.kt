package cr.ac.utn.proyectoempleoscr

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat


class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnSeeJobs = findViewById<Button>(R.id.btnSeeJob)
        btnSeeJobs.setOnClickListener(View.OnClickListener{ view ->
            Util.Util.openActivity(this, MainJobs::class.java)
        })

        val btnPostaJobs = findViewById<Button>(R.id.btnPostJob)
        btnPostaJobs.setOnClickListener(View.OnClickListener{ view ->
            Util.Util.openActivity(this, MainJobs::class.java)
        })


    }
}
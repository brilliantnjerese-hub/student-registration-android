package com.example.studentregistrationform;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class ApiTestActivity extends Activity {

    private TextView resultText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 30, 30, 30);

        Button testButton = new Button(this);
        testButton.setText(R.string.test_button);

        resultText = new TextView(this);
        resultText.setTextSize(15);
        resultText.setText(R.string.test_initial);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(resultText);

        layout.addView(testButton);
        layout.addView(scrollView);

        setContentView(layout);

        testConnection();

        testButton.setOnClickListener(v -> testConnection());
    }

    private void testConnection() {

        resultText.setText(R.string.test_initial);

        ApiClient.get("get_students.php", new ApiClient.ApiCallback() {

            @Override
            public void onSuccess(String response) {
                resultText.setText(
                        getString(R.string.connection_success, response)
                );
            }

            @Override
            public void onError(String error) {
                resultText.setText(
                        getString(R.string.connection_failed, error)
                );
            }
        });
    }
}

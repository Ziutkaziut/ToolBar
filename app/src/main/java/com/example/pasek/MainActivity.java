package com.example.pasek;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etOrder;
    private View sectionForm;
    private View sectionSettings;

    private SwitchMaterial swNotifications;
    private SwitchMaterial swDark;
    private SwitchMaterial swSound;
    private SwitchMaterial swAutosave;
    private TextView tvActiveSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        applyTopInset(toolbar);
        setSupportActionBar(toolbar);
        setTitle(getString(R.string.title_main));

        etName = findViewById(R.id.etName);
        etOrder = findViewById(R.id.etOrder);
        sectionForm = findViewById(R.id.sectionForm);
        sectionSettings = findViewById(R.id.sectionSettings);

        Button btnOpenDetails = findViewById(R.id.btnOpenDetails);
        btnOpenDetails.setOnClickListener(v -> openDetails());

        setUpBottomNavigation();
        setUpSettings();
    }

    private void applyTopInset(View target) {
        ViewCompat.setOnApplyWindowInsetsListener(target, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars());
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                mlp.topMargin = bars.top;
                v.setLayoutParams(mlp);
            }
            return windowInsets;
        });
    }

    private void setUpSettings() {
        swNotifications = findViewById(R.id.swNotifications);
        swDark = findViewById(R.id.swDark);
        swSound = findViewById(R.id.swSound);
        swAutosave = findViewById(R.id.swAutosave);
        tvActiveSettings = findViewById(R.id.tvActiveSettings);

        CompoundButton.OnCheckedChangeListener listener = (buttonView, isChecked) -> updateActiveSettingsText();

        swNotifications.setOnCheckedChangeListener(listener);
        swDark.setOnCheckedChangeListener(listener);
        swSound.setOnCheckedChangeListener(listener);
        swAutosave.setOnCheckedChangeListener(listener);

        applyDefaultSwitchStates();
    }

    private void applyDefaultSwitchStates() {
        swNotifications.setChecked(true);
        swDark.setChecked(false);
        swSound.setChecked(true);
        swAutosave.setChecked(false);
        updateActiveSettingsText();
    }

    private void updateActiveSettingsText() {
        List<String> enabled = new ArrayList<>();
        if (swNotifications.isChecked()) {
            enabled.add(getString(R.string.setting_notifications));
        }
        if (swDark.isChecked()) {
            enabled.add(getString(R.string.setting_dark));
        }
        if (swSound.isChecked()) {
            enabled.add(getString(R.string.setting_sound));
        }
        if (swAutosave.isChecked()) {
            enabled.add(getString(R.string.setting_autosave));
        }

        if (enabled.isEmpty()) {
            tvActiveSettings.setText(getString(R.string.active_settings_none));
        } else {
            String joined = String.join(", ", enabled);
            tvActiveSettings.setText(getString(R.string.active_settings_prefix, joined));
        }
    }

    private void showResetDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_reset_title)
                .setMessage(R.string.dialog_reset_message)
                .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                    applyDefaultSwitchStates();
                    Toast.makeText(this, R.string.defaults_restored, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.dialog_no, null)
                .show();
    }

    private void openDetails() {
        String order = etOrder.getText().toString().trim();
        if (order.isEmpty()) {
            order = getString(R.string.hint_order);
        }

        Intent intent = new Intent(this, DetailsActivity.class);
        intent.putExtra(DetailsActivity.EXTRA_ORDER_ITEM, order);
        startActivity(intent);
    }

    private void setUpBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_form) {
                showSection(true);
                return true;
            } else if (id == R.id.nav_settings) {
                showSection(false);
                return true;
            }
            return false;
        });
    }

    private void showSection(boolean form) {
        if (form) {
            sectionForm.setVisibility(View.VISIBLE);
            sectionSettings.setVisibility(View.GONE);
        } else {
            sectionForm.setVisibility(View.GONE);
            sectionSettings.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_share) {
            share();
            return true;
        } else if (id == R.id.action_clear) {
            clearForm();
            return true;
        } else if (id == R.id.action_reset_defaults) {
            showResetDialog();
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void clearForm() {
        etName.setText("");
        etOrder.setText("");
        Toast.makeText(this, R.string.cleared, Toast.LENGTH_SHORT).show();
    }

    private void share() {
        String name = etName.getText().toString().trim();
        String order = etOrder.getText().toString().trim();
        String combined = name;
        if (!order.isEmpty()) {
            combined = combined.isEmpty() ? order : combined + " - " + order;
        }

        if (combined.isEmpty()) {
            Toast.makeText(this, R.string.nothing_to_share, Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, combined);

        try {
            startActivity(Intent.createChooser(intent, getString(R.string.share_via)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.error_no_app, Toast.LENGTH_SHORT).show();
        }
    }
}
package com.example.modul_5;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ElectricityCalculatorActivity extends AppCompatActivity {

    private static class DeviceItem {
        final String name;
        final double watt;
        final int units;
        final double hoursPerDay;

        DeviceItem(String name, double watt, int units, double hoursPerDay) {
            this.name = name;
            this.watt = watt;
            this.units = units;
            this.hoursPerDay = hoursPerDay;
        }

        double getDailyKwh() {
            return (watt * units * hoursPerDay) / 1000.0;
        }
    }

    private final Map<String, Double> tariffMap = new LinkedHashMap<>();
    private final List<DeviceItem> deviceList = new ArrayList<>();
    private final NumberFormat rupiahFormat = NumberFormat.getNumberInstance(new Locale("id", "ID"));

    private AutoCompleteTextView actvTariffGroup;
    private TextInputLayout tilTariffRate;
    private TextInputLayout tilPowerWatt;
    private TextInputLayout tilUnitCount;
    private TextInputLayout tilHoursPerDay;
    private TextInputEditText etTariffRate;
    private TextInputEditText etDeviceName;
    private TextInputEditText etPowerWatt;
    private TextInputEditText etUnitCount;
    private TextInputEditText etHoursPerDay;

    private LinearLayout llDeviceContainer;
    private TextView tvEmptyDevices;
    private TextView tvMonthlyCost;
    private TextView tvDailyCost;
    private TextView tvDailyKwh;
    private TextView tvMonthlyKwh;
    private TextView tvUsageCategory;
    private TextView tvUsageAdvice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_electricity_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rupiahFormat.setMaximumFractionDigits(0);

        initViews();
        setupTariffDropdown();
        setupPresets();
        setupButtons();
    }

    private void initViews() {
        actvTariffGroup = findViewById(R.id.actvTariffGroup);
        tilTariffRate = findViewById(R.id.tilTariffRate);
        tilPowerWatt = findViewById(R.id.tilPowerWatt);
        tilUnitCount = findViewById(R.id.tilUnitCount);
        tilHoursPerDay = findViewById(R.id.tilHoursPerDay);

        etTariffRate = findViewById(R.id.etTariffRate);
        etDeviceName = findViewById(R.id.etDeviceName);
        etPowerWatt = findViewById(R.id.etPowerWatt);
        etUnitCount = findViewById(R.id.etUnitCount);
        etHoursPerDay = findViewById(R.id.etHoursPerDay);

        llDeviceContainer = findViewById(R.id.llDeviceContainer);
        tvEmptyDevices = findViewById(R.id.tvEmptyDevices);
        tvMonthlyCost = findViewById(R.id.tvMonthlyCost);
        tvDailyCost = findViewById(R.id.tvDailyCost);
        tvDailyKwh = findViewById(R.id.tvDailyKwh);
        tvMonthlyKwh = findViewById(R.id.tvMonthlyKwh);
        tvUsageCategory = findViewById(R.id.tvUsageCategory);
        tvUsageAdvice = findViewById(R.id.tvUsageAdvice);
    }

    private void setupTariffDropdown() {
        tariffMap.put("900 VA (R-1/TR Subsidi)", 605.0);
        tariffMap.put("900 VA (R-1M Non-Subsidi)", 1352.0);
        tariffMap.put("1300 VA (R-1/TR)", 1444.70);
        tariffMap.put("2200 VA (R-1/TR)", 1444.70);
        tariffMap.put("3500–5500 VA (R-2/TR)", 1699.53);
        tariffMap.put("Custom Tarif", null);

        List<String> labels = new ArrayList<>(tariffMap.keySet());
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                labels
        );
        actvTariffGroup.setAdapter(adapter);

        String defaultGroup = "1300 VA (R-1/TR)";
        actvTariffGroup.setText(defaultGroup, false);
        etTariffRate.setText(String.valueOf(tariffMap.get(defaultGroup)));

        actvTariffGroup.setOnItemClickListener((parent, view, position, id) -> {
            String selected = labels.get(position);
            Double rate = tariffMap.get(selected);
            if (rate != null) {
                etTariffRate.setText(String.valueOf(rate));
                tilTariffRate.setError(null);
            } else {
                etTariffRate.setText("");
                etTariffRate.requestFocus();
            }
            if (!deviceList.isEmpty()) {
                recalculateFromList();
            }
        });
    }

    private void setupPresets() {
        bindPreset(R.id.chipAc, "AC", 800, 1, 8);
        bindPreset(R.id.chipFridge, "Kulkas", 120, 1, 24);
        bindPreset(R.id.chipTv, "TV LED", 80, 1, 5);
        bindPreset(R.id.chipLaptop, "Laptop", 65, 1, 6);
        bindPreset(R.id.chipWasher, "Mesin Cuci", 350, 1, 1.5);
        bindPreset(R.id.chipLamp, "Lampu LED", 12, 4, 10);
    }

    private void bindPreset(int chipId, String name, int watt, int units, double hours) {
        Chip chip = findViewById(chipId);
        chip.setOnClickListener(v -> {
            etDeviceName.setText(name);
            etPowerWatt.setText(String.valueOf(watt));
            etUnitCount.setText(String.valueOf(units));
            etHoursPerDay.setText(String.valueOf(hours));
            tilPowerWatt.setError(null);
            tilUnitCount.setError(null);
            tilHoursPerDay.setError(null);
        });
    }

    private void setupButtons() {
        MaterialButton btnAddDevice = findViewById(R.id.btnAddDevice);
        MaterialButton btnCalculate = findViewById(R.id.btnCalculate);
        MaterialButton btnReset = findViewById(R.id.btnReset);
        MaterialButton btnBackHome = findViewById(R.id.btnBackHome);

        btnAddDevice.setOnClickListener(v -> addDeviceToList());
        btnCalculate.setOnClickListener(v -> calculateBill());
        btnReset.setOnClickListener(v -> resetAll());
        btnBackHome.setOnClickListener(v -> finish());
    }

    private DeviceItem parseCurrentDeviceInput() {
        tilPowerWatt.setError(null);
        tilUnitCount.setError(null);
        tilHoursPerDay.setError(null);

        String nameStr = getText(etDeviceName);
        String wattStr = getText(etPowerWatt);
        String unitStr = getText(etUnitCount);
        String hoursStr = getText(etHoursPerDay);

        if (TextUtils.isEmpty(wattStr) || TextUtils.isEmpty(unitStr) || TextUtils.isEmpty(hoursStr)) {
            if (TextUtils.isEmpty(wattStr)) tilPowerWatt.setError("Wajib diisi");
            if (TextUtils.isEmpty(unitStr)) tilUnitCount.setError("Wajib diisi");
            if (TextUtils.isEmpty(hoursStr)) tilHoursPerDay.setError("Wajib diisi");
            Toast.makeText(this, R.string.error_empty_input, Toast.LENGTH_SHORT).show();
            return null;
        }

        try {
            double watt = Double.parseDouble(wattStr);
            int units = Integer.parseInt(unitStr);
            double hours = Double.parseDouble(hoursStr);

            if (watt <= 0 || units <= 0 || hours <= 0 || hours > 24) {
                Toast.makeText(this, R.string.error_invalid_input, Toast.LENGTH_SHORT).show();
                return null;
            }

            String deviceName = TextUtils.isEmpty(nameStr)
                    ? "Perangkat #" + (deviceList.size() + 1)
                    : nameStr;
            return new DeviceItem(deviceName, watt, units, hours);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_invalid_input, Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private Double parseTariffRate() {
        tilTariffRate.setError(null);
        String rateStr = getText(etTariffRate);
        if (TextUtils.isEmpty(rateStr)) {
            tilTariffRate.setError("Wajib diisi");
            Toast.makeText(this, R.string.error_empty_input, Toast.LENGTH_SHORT).show();
            return null;
        }
        try {
            double rate = Double.parseDouble(rateStr);
            if (rate <= 0) {
                tilTariffRate.setError("Harus > 0");
                Toast.makeText(this, R.string.error_invalid_input, Toast.LENGTH_SHORT).show();
                return null;
            }
            return rate;
        } catch (NumberFormatException e) {
            tilTariffRate.setError("Tidak valid");
            return null;
        }
    }

    private void addDeviceToList() {
        DeviceItem item = parseCurrentDeviceInput();
        if (item == null) return;

        deviceList.add(item);
        renderDeviceList();
        clearDeviceInputs();

        Double rate = parseTariffRate();
        if (rate != null) {
            updateResultUi(calculateTotalDailyKwh(deviceList), rate);
        }
    }

    private void calculateBill() {
        Double rate = parseTariffRate();
        if (rate == null) return;

        if (deviceList.isEmpty()) {
            DeviceItem singleItem = parseCurrentDeviceInput();
            if (singleItem == null) return;
            updateResultUi(singleItem.getDailyKwh(), rate);
        } else {
            updateResultUi(calculateTotalDailyKwh(deviceList), rate);
        }
    }

    private void recalculateFromList() {
        Double rate = parseTariffRate();
        if (rate == null || deviceList.isEmpty()) return;
        updateResultUi(calculateTotalDailyKwh(deviceList), rate);
    }

    private double calculateTotalDailyKwh(List<DeviceItem> items) {
        double total = 0;
        for (DeviceItem item : items) {
            total += item.getDailyKwh();
        }
        return total;
    }

    private void renderDeviceList() {
        llDeviceContainer.removeAllViews();
        if (deviceList.isEmpty()) {
            tvEmptyDevices.setVisibility(View.VISIBLE);
            llDeviceContainer.setVisibility(View.GONE);
            return;
        }

        tvEmptyDevices.setVisibility(View.GONE);
        llDeviceContainer.setVisibility(View.VISIBLE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < deviceList.size(); i++) {
            final int index = i;
            DeviceItem item = deviceList.get(i);
            View row = inflater.inflate(R.layout.item_device_usage, llDeviceContainer, false);

            TextView tvName = row.findViewById(R.id.tvItemName);
            TextView tvDetail = row.findViewById(R.id.tvItemDetail);
            TextView tvKwh = row.findViewById(R.id.tvItemKwh);
            ImageButton btnRemove = row.findViewById(R.id.btnRemoveItem);

            tvName.setText(item.name);
            tvDetail.setText(String.format(
                    Locale.US,
                    "%.0fW × %d unit × %.1f jam/hari",
                    item.watt, item.units, item.hoursPerDay
            ));
            tvKwh.setText(String.format(Locale.US, "%.2f kWh", item.getDailyKwh()));

            btnRemove.setOnClickListener(v -> {
                deviceList.remove(index);
                renderDeviceList();
                if (deviceList.isEmpty()) {
                    resetResultUi();
                } else {
                    recalculateFromList();
                }
            });

            llDeviceContainer.addView(row);
        }
    }

    private void updateResultUi(double dailyKwh, double tariffPerKwh) {
        double monthlyKwh = dailyKwh * 30.0;
        double dailyCost = dailyKwh * tariffPerKwh;
        double monthlyCost = monthlyKwh * tariffPerKwh;

        tvDailyKwh.setText(String.format(Locale.US, "%.2f kWh", dailyKwh));
        tvMonthlyKwh.setText(String.format(Locale.US, "%.1f kWh", monthlyKwh));
        tvDailyCost.setText("Rp " + rupiahFormat.format(Math.round(dailyCost)));
        tvMonthlyCost.setText("Rp " + rupiahFormat.format(Math.round(monthlyCost)));

        String category;
        String advice;
        int textColorRes;
        int bgColorRes;

        if (monthlyKwh < 150.0) {
            category = "Hemat Energi";
            advice = "Konsumsi listrik Anda tergolong hemat. Pertahankan kebiasaan mematikan perangkat saat tidak digunakan.";
            textColorRes = R.color.usage_hemat;
            bgColorRes = R.color.usage_hemat_bg;
        } else if (monthlyKwh < 350.0) {
            category = "Pemakaian Normal";
            advice = "Konsumsi listrik rumah tangga berada pada batas wajar. Pastikan suhu AC di kisaran 24–26°C agar tetap efisien.";
            textColorRes = R.color.usage_normal;
            bgColorRes = R.color.usage_normal_bg;
        } else if (monthlyKwh < 600.0) {
            category = "Mulai Boros";
            advice = "Penggunaan daya cukup tinggi. Pertimbangkan mengurangi jam operasional perangkat berdaya besar seperti AC atau pemanas.";
            textColorRes = R.color.usage_warning;
            bgColorRes = R.color.usage_warning_bg;
        } else {
            category = "Sangat Boros";
            advice = "Tagihan berpotensi membengkak! Evaluasi perangkat dengan durasi nyala lama dan gunakan peralatan berlabel hemat energi.";
            textColorRes = R.color.usage_boros;
            bgColorRes = R.color.usage_boros_bg;
        }

        int textColor = ContextCompat.getColor(this, textColorRes);
        int bgColor = ContextCompat.getColor(this, bgColorRes);

        tvMonthlyCost.setTextColor(textColor);
        tvUsageCategory.setVisibility(View.VISIBLE);
        tvUsageCategory.setText(category);
        tvUsageCategory.setTextColor(textColor);

        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(100f);
        pill.setColor(bgColor);
        tvUsageCategory.setBackground(pill);

        tvUsageAdvice.setText(advice);
    }

    private void clearDeviceInputs() {
        etDeviceName.setText("");
        etPowerWatt.setText("");
        etUnitCount.setText("1");
        etHoursPerDay.setText("");
        tilPowerWatt.setError(null);
        tilUnitCount.setError(null);
        tilHoursPerDay.setError(null);
    }

    private void resetResultUi() {
        tvMonthlyCost.setText("Rp 0");
        tvMonthlyCost.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        tvDailyCost.setText("Rp 0");
        tvDailyKwh.setText("0 kWh");
        tvMonthlyKwh.setText("0 kWh");
        tvUsageCategory.setVisibility(View.GONE);
        tvUsageAdvice.setText(R.string.result_placeholder);
    }

    private void resetAll() {
        deviceList.clear();
        renderDeviceList();
        clearDeviceInputs();
        resetResultUi();
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }
}

package com.example.fragmentandroidxapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

public class DynamicNoteFragment extends Fragment {

    private static final String ARG_NOTE_NUMBER = "arg_note_number";

    public DynamicNoteFragment() {
        super(R.layout.fragment_dynamic_note);
    }

    public static Bundle createArgs(int noteNumber) {
        Bundle args = new Bundle();
        args.putInt(ARG_NOTE_NUMBER, noteNumber);
        return args;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int number = getArguments() != null ? getArguments().getInt(ARG_NOTE_NUMBER, 1) : 1;
        TextView tvTitle = view.findViewById(R.id.tv_dynamic_title);
        tvTitle.setText(getString(R.string.dynamic_note_title, number));

        MaterialButton btnRemove = view.findViewById(R.id.btn_remove_dynamic);
        btnRemove.setOnClickListener(v -> getParentFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_right)
                .remove(this)
                .commit());
    }
}

package com.example.modul6;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

public class DynamicNoteFragment extends Fragment {

    private static final String ARG_NOTE_NUMBER = "arg_note_number";

    public DynamicNoteFragment() {
        // Required empty public constructor
    }

    public static DynamicNoteFragment newInstance(int noteNumber) {
        DynamicNoteFragment fragment = new DynamicNoteFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_NOTE_NUMBER, noteNumber);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dynamic_note, container, false);

        int number = getArguments() != null ? getArguments().getInt(ARG_NOTE_NUMBER, 1) : 1;
        TextView tvTitle = view.findViewById(R.id.tv_dynamic_title);
        tvTitle.setText(getString(R.string.dynamic_note_title, number));

        MaterialButton btnRemove = view.findViewById(R.id.btn_remove_dynamic);
        btnRemove.setOnClickListener(v -> getParentFragmentManager().beginTransaction()
                .setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_right)
                .remove(this)
                .commit());

        return view;
    }
}

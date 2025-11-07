package com.example.attendanceapp;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.VH> {

    List<PersonModel> list;

    public AttendanceAdapter(List<PersonModel> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_person, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int pos) {
        PersonModel p = list.get(pos);
        holder.txtName.setText(p.name + (" (" + p.role + ")"));
        holder.checkPresent.setChecked(p.present);
        holder.editMilk.setText(p.milkQty);

        // enable milk field only for MILKMAN
//        if("MILKMAN".equals(p.role)){
//            holder.editMilk.setEnabled(true);
//        } else {
        holder.editMilk.setEnabled(false);
//            holder.editMilk.setText(""); p.milkQty = "";
//        }

        holder.checkPresent.setOnCheckedChangeListener((b, checked) -> {
            p.present = checked;
            if (!checked) {
                p.milkQty = "0";
            } else {
                holder.editMilk.setEnabled(true);
                holder.editMilk.setText(p.defaultValue);
            }

        });
        holder.editMilk.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) p.milkQty = holder.editMilk.getText().toString();
        });

        holder.editMilk.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Update model as user types
                String val = s.toString().trim();
                if (val.isEmpty()) val = "0"; // default to 0
                p.milkQty = val;
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void commitEdits() {
        // no-op; focus listeners capture edits.
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtName;
        CheckBox checkPresent;
        EditText editMilk;

        public VH(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            checkPresent = itemView.findViewById(R.id.checkPresent);
            editMilk = itemView.findViewById(R.id.editMilk);
        }
    }
}

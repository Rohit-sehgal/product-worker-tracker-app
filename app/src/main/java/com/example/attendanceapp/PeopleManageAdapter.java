package com.example.attendanceapp;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PeopleManageAdapter extends RecyclerView.Adapter<PeopleManageAdapter.VH> {
    List<PersonModel> list;
    Storage storage;
    Context ctx;

    public PeopleManageAdapter(List<PersonModel> list, Storage storage, Context ctx){
        this.list = list; this.storage = storage; this.ctx = ctx;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_person_manage, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        PersonModel p = list.get(position);
        holder.tvName.setText(p.name);
        holder.tvRole.setText(p.role);
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(ctx).setTitle("Delete").setMessage("Delete " + p.name + "?")
                .setPositiveButton("Yes", (d, w) -> {
                    list.remove(p);
                    storage.savePeople(list);
                    notifyDataSetChanged();
                }).setNegativeButton("No", null).show();
        });
    }

    @Override public int getItemCount(){ return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvRole; Button btnDelete;
        public VH(@NonNull View itemView){ super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvRole = itemView.findViewById(R.id.tvRole);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}

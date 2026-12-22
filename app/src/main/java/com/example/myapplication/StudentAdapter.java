package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private List<Student> studentList;

    public StudentAdapter(List<Student> studentList) {
        this.studentList = studentList;
    }

    public void setStudentList(List<Student> studentList) {
        this.studentList = studentList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);
        holder.tvDocumentId.setText(student.getDocumentId());
        holder.tvStudentName.setText("Name: " + student.getName());
        holder.tvStudentSection.setText("Section: " + student.getSection());
        holder.tvSectionBadge.setText("Sec: " + student.getSection());
    }

    @Override
    public int getItemCount() {
        return studentList != null ? studentList.size() : 0;
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView tvDocumentId, tvStudentName, tvStudentSection, tvSectionBadge;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDocumentId = itemView.findViewById(R.id.tvDocumentId);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvStudentSection = itemView.findViewById(R.id.tvStudentSection);
            tvSectionBadge = itemView.findViewById(R.id.tvSectionBadge);
        }
    }
}

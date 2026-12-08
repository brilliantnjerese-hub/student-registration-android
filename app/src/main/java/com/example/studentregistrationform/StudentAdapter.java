package com.example.studentregistrationform;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class StudentAdapter extends ArrayAdapter<String> {

    private final Context context;
    private final ArrayList<String> students;

    public StudentAdapter(Context context, ArrayList<String> students) {

        super(context, R.layout.student_list_item, students);

        this.context = context;
        this.students = students;
    }

    @Override
    public View getView(
            int position,
            View convertView,
            ViewGroup parent
    ) {

        View view = convertView;

        if (view == null) {

            LayoutInflater inflater =
                    LayoutInflater.from(context);

            view = inflater.inflate(
                    R.layout.student_list_item,
                    parent,
                    false
            );
        }

        TextView tvStudentItem =
                view.findViewById(R.id.tvStudentItem);

        tvStudentItem.setText(students.get(position));

        return view;
    }
}

package com.siralink.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.siralink.app.R;
import com.siralink.app.data.models.Job;
import com.siralink.app.data.models.Skill;
import java.util.ArrayList;
import java.util.List;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.JobViewHolder> {

    private List<Job> jobList = new ArrayList<>();
    private final OnJobClickListener listener;

    public interface OnJobClickListener {
        void onJobClick(Job job);
    }

    public JobAdapter(OnJobClickListener listener) {
        this.listener = listener;
    }

    public void setJobList(List<Job> jobs) {
        this.jobList = jobs != null ? jobs : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_job, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        holder.bind(jobList.get(position));
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    class JobViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCompany, tvLocation, tvSalary, tvFeatured;
        ImageView ivLogo;
        ChipGroup chipGroupSkills;

        JobViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvJobTitle);
            tvCompany = itemView.findViewById(R.id.tvCompanyName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvSalary = itemView.findViewById(R.id.tvSalary);
            tvFeatured = itemView.findViewById(R.id.tvFeatured);
            ivLogo = itemView.findViewById(R.id.ivCompanyLogo);
            chipGroupSkills = itemView.findViewById(R.id.chipGroupSkills);
        }

        void bind(Job job) {
            // 1. Set Title and Location with fallback
            tvTitle.setText(job.getTitle() != null ? job.getTitle() : "Position Available");
            tvLocation.setText(job.getLocation() != null ? job.getLocation() : "Not Specified");

            // 2. Handle Nested Company Data Safely
            if (job.getCompany() != null) {
                tvCompany.setText(job.getCompany().getName() != null ? job.getCompany().getName() : "SiraLink Employer");

                Glide.with(itemView.getContext())
                        .load(job.getCompany().getLogoUrl())
                        .placeholder(R.drawable.ic_company_placeholder)
                        .error(R.drawable.ic_company_placeholder)
                        .into(ivLogo);
            } else {
                tvCompany.setText("Employer Not Specified");
                ivLogo.setImageResource(R.drawable.ic_company_placeholder);
            }

            // 3. Format Salary Range
            if (job.getSalaryMin() != null && job.getSalaryMax() != null) {
                // Formatting to show decimals if necessary, or whole numbers
                String min = String.valueOf(job.getSalaryMin().intValue());
                String max = String.valueOf(job.getSalaryMax().intValue());
                tvSalary.setText(String.format("ETB %s - %s", min, max));
            } else {
                tvSalary.setText("Competitive Salary");
            }

            // 4. Featured Badge Visibility
            tvFeatured.setVisibility(job.isFeatured() ? View.VISIBLE : View.GONE);

            // 5. Dynamic Skill Chips
            chipGroupSkills.removeAllViews();
            if (job.getSkills() != null && !job.getSkills().isEmpty()) {
                chipGroupSkills.setVisibility(View.VISIBLE);
                for (Skill skill : job.getSkills()) {
                    if (skill.getName() != null) {
                        Chip chip = new Chip(itemView.getContext());
                        chip.setText(skill.getName());
                        chip.setClickable(false);
                        chip.setCheckable(false);
                        // Optional: Apply your green theme colors here
                        chipGroupSkills.addView(chip);
                    }
                }
            } else {
                chipGroupSkills.setVisibility(View.GONE);
            }

            // 6. Click Listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onJobClick(job);
                }
            });
        }
    }
}
package com.example.runna;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.ArrayList;
import java.util.List;

public class CreateWorkoutPagerAdapter extends FragmentStateAdapter {

    private static final int NUM_PAGES = 4;

    // Store fragments in list for easy access
    private List<Fragment> fragments = new ArrayList<>();

    public CreateWorkoutPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);

        // Initialize fragments
        fragments.add(new BasicInfoFragment());
        fragments.add(new ExercisesFragment());
        fragments.add(new EquipmentFragment());
        fragments.add(new ReviewFragment());
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return fragments.get(position);
    }

    @Override
    public int getItemCount() {
        return NUM_PAGES;
    }

    // Getter methods for fragments with proper casting
    public BasicInfoFragment getBasicInfoFragment() {
        return (BasicInfoFragment) fragments.get(0);
    }

    public ExercisesFragment getExercisesFragment() {
        return (ExercisesFragment) fragments.get(1);
    }

    public EquipmentFragment getEquipmentFragment() {
        return (EquipmentFragment) fragments.get(2);
    }

    public ReviewFragment getReviewFragment() {
        return (ReviewFragment) fragments.get(3);
    }
}
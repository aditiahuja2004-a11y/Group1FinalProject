package com.example.nutrilicious;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class LoginSignupAdapter extends FragmentStateAdapter {
    public LoginSignupAdapter(@NonNull FragmentManager fragmentManager, Lifecycle lifecycle) {
        super(fragmentManager, lifecycle);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch(position)
        {
            case 0:
            {
                Fragment_Login fragment1=new Fragment_Login();
                return fragment1;
            }
            case 1:
            {
                FragmentSignUp fragment2=new FragmentSignUp();
                return fragment2;
            }
            default:
            {
                return new Fragment_Login();
            }
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}

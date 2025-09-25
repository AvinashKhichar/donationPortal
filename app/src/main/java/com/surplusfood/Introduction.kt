package com.surplusfood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.surplusfood.databinding.IntroductionBinding

class Introduction : Fragment(R.layout.introduction) {
    private lateinit var binding: IntroductionBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container : ViewGroup?,
        savedInstanceState : Bundle?
    ):View?{
        binding = IntroductionBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view:View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)

        binding.startButton.setOnClickListener{
            findNavController().navigate(R.id.action_introduction_to_accountOption)
        }
    }
}
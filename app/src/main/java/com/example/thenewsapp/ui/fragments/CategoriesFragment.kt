package com.example.thenewsapp.ui.fragments

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.thenewsapp.R
import com.example.thenewsapp.adapters.NewsAdapter
import com.example.thenewsapp.databinding.FragmentCategoriesBinding
import com.example.thenewsapp.ui.NewsActivity
import com.example.thenewsapp.ui.NewsViewModel
import com.example.thenewsapp.util.Resource
import com.google.android.material.tabs.TabLayout

class CategoriesFragment : Fragment(R.layout.fragment_categories) {

    lateinit var viewModel: NewsViewModel
    lateinit var newsAdapter: NewsAdapter
    private var _binding: FragmentCategoriesBinding? = null
    private val binding get() = _binding!!

    // Updated categories to match NewsData.io supported list
    private val categories = listOf(
        "Top", "Business", "Entertainment", "Environment", "Food", 
        "Health", "Politics", "Science", "Sports", "Technology", 
        "Tourism", "World"
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCategoriesBinding.bind(view)

        viewModel = (activity as NewsActivity).newsViewModel
        setupRecyclerView()
        setupTabLayout()

        newsAdapter.setOnItemClickListener {
            val bundle = Bundle().apply {
                putSerializable("article", it)
            }
            findNavController().navigate(
                R.id.action_categoriesFragment_to_articleFragment,
                bundle
            )
        }

        viewModel.headlines.observe(viewLifecycleOwner) { response ->
            when (response) {
                is Resource.Success -> {
                    hideShimmer()
                    response.data?.let { newsResponse ->
                        newsAdapter.differ.submitList(newsResponse.articles.toList())
                    }
                }
                is Resource.Error -> {
                    hideShimmer()
                    response.message?.let { message ->
                        Toast.makeText(activity, "Error: $message", Toast.LENGTH_LONG).show()
                    }
                }
                is Resource.Loading -> {
                    showShimmer()
                }
            }
        }
    }

    private fun setupTabLayout() {
        binding.tabLayout.clearOnTabSelectedListeners()
        
        val tabListener = object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.text?.toString()?.lowercase()?.let { category ->
                    fetchCategoryNews(category)
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {
                tab?.text?.toString()?.lowercase()?.let { category ->
                    fetchCategoryNews(category, forceRefresh = true)
                }
            }
        }
        
        binding.tabLayout.addOnTabSelectedListener(tabListener)

        if (binding.tabLayout.tabCount == 0) {
            categories.forEach { category ->
                binding.tabLayout.addTab(binding.tabLayout.newTab().setText(category))
            }
        } else {
            // Ensure the current tab is loaded on re-entry
            val currentTab = binding.tabLayout.getTabAt(binding.tabLayout.selectedTabPosition)
            currentTab?.text?.toString()?.lowercase()?.let {
                fetchCategoryNews(it)
            }
        }
    }

    private fun fetchCategoryNews(category: String, forceRefresh: Boolean = false) {
        viewModel.getHeadlines("us", category, forceRefresh)
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter()
        binding.rvCategoryNews.apply {
            adapter = newsAdapter
            layoutManager = LinearLayoutManager(activity)
            setHasFixedSize(true)
        }
    }

    private fun showShimmer() {
        binding.shimmerFrameLayout.visibility = View.VISIBLE
        binding.shimmerFrameLayout.startShimmer()
        binding.rvCategoryNews.visibility = View.GONE
    }

    private fun hideShimmer() {
        binding.shimmerFrameLayout.stopShimmer()
        binding.shimmerFrameLayout.visibility = View.GONE
        binding.rvCategoryNews.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

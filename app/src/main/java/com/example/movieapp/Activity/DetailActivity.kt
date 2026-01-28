package com.example.movieapp.Activity

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View.GONE
import android.view.View.VISIBLE
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.movieapp.Adapter.ImageListAdapter
import com.example.movieapp.Adapter.ReviewAdapter
import com.example.movieapp.R
import com.example.movieapp.Utils.ApiUtils
import com.example.movieapp.ViewModel.DetailViewModel
import com.example.movieapp.databinding.ActivityDetailBinding
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * DetailActivity - Màn hình chi tiết phim
 * Hiển thị thông tin chi tiết, hình ảnh, video và đánh giá của phim
 */
class DetailActivity : AppCompatActivity() {
    private var idFilm: Int = 0
    private lateinit var binding: ActivityDetailBinding
    private val viewModel: DetailViewModel by viewModels()
    // Lưu thông tin video hiện tại (nếu API trả về)
    private var currentVideoKey: String? = null
    private var currentVideoSite: String? = null
    private var currentMediaUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        idFilm = intent.getIntExtra("id", 0)

        initView()
        setupObservers()
        viewModel.loadAllMovieData(idFilm)
    }

    /**
     * Khởi tạo các view components
     */
    private fun initView() {
        binding.rcImage.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        // RecyclerView cho đánh giá
        binding.rcReviews.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        // RecyclerView cho diễn viên (horizontal)
        binding.rcCast.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        binding.imgBack.setOnClickListener {
            finish()
        }
        // Nút Play góc trên phải: giữ hành vi cũ — luôn hiển thị dialog yêu cầu người dùng nhập URL (MP4/HLS)
        binding.imgPlayTop.setOnClickListener {
            promptForMediaUrl()
        }
    }

    /**
     * Setup LiveData observers để cập nhật UI khi data thay đổi
     */
    private fun setupObservers() {
        // Observe Movie Details
        viewModel.movieDetails.observe(this, Observer { details ->
            details?.let {
                displayMovieDetails(it)
            }
        })

        // Observe Movie Images
        viewModel.movieImages.observe(this, Observer { images ->
            images?.let {
                val imageList = mutableListOf<Any>()
                imageList.addAll(it.backdrops.take(10))
                if (imageList.size < 5) {
                    imageList.addAll(it.posters.take(5))
                }
                if (imageList.isNotEmpty()) {
                    val adapterImgList = ImageListAdapter(imageList, this)
                    binding.rcImage.adapter = adapterImgList
                }
            }
        })

        // Observe Movie Videos (trailer/teaser)
        viewModel.movieVideos.observe(this, Observer { videos ->
            videos?.let {
                val allVideos = it.results
                if (allVideos.isNotEmpty()) {
                    // 1) Ưu tiên YouTube trailer/teaser
                    val youtubeTrailers = allVideos.filter { v ->
                        v.site.equals("YouTube", true) && (v.type.equals("trailer", true) || v.type.equals("teaser", true))
                    }
                    // 2) Nếu không có trailer/teaser, lấy bất kỳ video YouTube nào
                    val youtubeAny = allVideos.filter { v -> v.site.equals("YouTube", true) }
                    // 3) Nếu vẫn không có YouTube, fallback sang video đầu tiên trả về
                    val firstVideo = when {
                        youtubeTrailers.isNotEmpty() -> youtubeTrailers[0]
                        youtubeAny.isNotEmpty() -> youtubeAny[0]
                        else -> allVideos[0]
                    }

                    // Lưu thông tin video để dùng khi click
                    currentVideoKey = firstVideo.key
                    currentVideoSite = firstVideo.site
                    currentMediaUrl = null

                    // Hiển thị tiêu đề trailer và nút mở YouTube (chú thích tiếng Việt)
                    binding.txtTrailer.visibility = VISIBLE
                    binding.btnOpenTrailer.visibility = VISIBLE
                    binding.btnOpenTrailer.setOnClickListener {
                        try {
                            if (!firstVideo.key.isNullOrEmpty()) {
                                // Mở trang TMDB với param #play=videoKey để phát trailer trên TMDB (moved to always open TMDB)
                                val movieTitle = viewModel.movieDetails.value?.title ?: viewModel.movieDetails.value?.original_title ?: ""
                                val releaseDate = viewModel.movieDetails.value?.release_date
                                val slug = buildTmdbSlug(movieTitle, releaseDate)
                                val tmdbUrl = "https://www.themoviedb.org/movie/${idFilm}-$slug#play=${firstVideo.key}"
                                // Mở TMDB trong WebView của app để đảm bảo trang TMDB được tải và tự play trailer
                                val intent = android.content.Intent(this, com.example.movieapp.Activity.VideoPlayerActivity::class.java)
                                intent.putExtra("tmdb_url", tmdbUrl)
                                startActivity(intent)
                            } else {
                                // Không có key => fallback mở YouTube search
                                openYoutubeSearch(viewModel.movieDetails.value?.title)
                            }
                        } catch (e: Exception) {
                            android.widget.Toast.makeText(this, "Không thể mở trailer", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    // Không có video từ TMDB => hiển thị nút và mở YouTube search khi bấm
                    binding.txtTrailer.visibility = VISIBLE
                    binding.btnOpenTrailer.visibility = VISIBLE
                    binding.btnOpenTrailer.setOnClickListener {
                        openYoutubeSearch(viewModel.movieDetails.value?.title)
                    }
                }
            }
        })

        // Observe Movie Credits (cast)
        viewModel.movieCredits.observe(this, Observer { credits ->
            credits?.let {
                // Lấy 5 diễn viên chính (hoặc ít hơn)
                val castList = it.cast
                if (castList.isNotEmpty()) {
                    // Hiển thị danh sách tên ngắn ở text và hiển thị RecyclerView diễn viên
                    val castNames = castList.take(5).map { c -> c.name }
                    binding.txtMovieActorInfo.text = castNames.joinToString(", ")
                    binding.rcCast.visibility = VISIBLE
                    binding.rcCast.adapter = com.example.movieapp.Adapter.CastAdapter(castList)
                } else {
                    binding.txtMovieActorInfo.text = "Không có thông tin diễn viên"
                    binding.rcCast.visibility = GONE
                }
            }
        })

        // Observe Movie Reviews
        viewModel.movieReviews.observe(this, Observer { reviews ->
            reviews?.let {
                if (it.results.isNotEmpty()) {
                    val reviewAdapter = ReviewAdapter(it.results.take(5))
                    binding.rcReviews.adapter = reviewAdapter
                    binding.rcReviews.visibility = VISIBLE
                    binding.txtReviews.visibility = VISIBLE
                } else {
                    // Hiển thị text "Đánh giá" ngay cả khi không có reviews
                    binding.txtReviews.visibility = VISIBLE
                    binding.rcReviews.visibility = GONE
                }
            }
        })

        // Observe loading states
        viewModel.isLoadingDetails.observe(this, Observer { isLoading ->
            binding.detailLoading.visibility = if (isLoading) VISIBLE else GONE
            binding.scrollView3.visibility = if (isLoading) GONE else VISIBLE
        })

        // Observe error messages
        viewModel.errorMessage.observe(this, Observer { error ->
            // TODO: Hiển thị error message cho user
        })
    }

    // Hiện dialog yêu cầu user dán URL media (MP4/HLS)
    private fun promptForMediaUrl() {
        val prefill = viewModel.movieDetails.value?.homepage ?: ""
        val editText = android.widget.EditText(this)
        editText.setText(prefill)
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Nhập URL phim (MP4/HLS)")
            .setView(editText)
            .setPositiveButton("Phát") { _, _ ->
                val url = editText.text.toString().trim()
                if (url.isNotEmpty()) {
                    val externalIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                    try {
                        startActivity(externalIntent)
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(this, "Không thể mở URL bằng ứng dụng bên ngoài", android.widget.Toast.LENGTH_SHORT).show()
                    }
                } else {
                    android.widget.Toast.makeText(this, "Vui lòng nhập URL", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    /**
     * Mở trang TMDB cho phim (fallback khi TMDB không có trailer key thì mở trang chung).
     * Nếu đã có `currentVideoKey` sẽ thêm fragment `#play=key` để TMDB tự phát trailer.
     */
    private fun openYoutubeSearch(movieTitle: String?) {
        val movieTitleVal = movieTitle?.trim().takeUnless { it.isNullOrEmpty() } ?: viewModel.movieDetails.value?.title ?: "movie"
        val releaseDate = viewModel.movieDetails.value?.release_date
        val slug = buildTmdbSlug(movieTitleVal, releaseDate)
        val key = currentVideoKey ?: ""
        val tmdbUrl = if (key.isNotEmpty()) {
            "https://www.themoviedb.org/movie/${idFilm}-$slug#play=$key"
        } else {
            "https://www.themoviedb.org/movie/${idFilm}-$slug"
        }

        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(tmdbUrl))
            startActivity(intent)
        } catch (e: Exception) {
            android.widget.Toast.makeText(this, "Không thể mở trang TMDB", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Trả về YouTube search URL dựa trên TMDB-style slug từ movie title.
     * Ví dụ: "The Housemaid (2025)" -> "the-housemaid-2025 trailer"
     */
    private fun getYoutubeSearchUrl(movieTitle: String?): String {
        val base = movieTitle?.trim().takeUnless { it.isNullOrEmpty() } ?: "Trailer"
        // Tạo slug kiểu TMDB: lowercase, chỉ giữ chữ/ số, thay khoảng trắng bằng '-'
        val slug = base
            .lowercase(Locale.getDefault())
            .replace("[^a-z0-9\\s]".toRegex(), "") // loại bỏ ký tự đặc biệt
            .replace("\\s+".toRegex(), "-") // thay khoảng trắng thành '-'
            .trim('-')
        val query = "$slug trailer"
        val encoded = android.net.Uri.encode(query)
        return "https://www.youtube.com/results?search_query=$encoded"
    }

    /**
     * Xây slug giống TMDB cho URL (thêm năm nếu có)
     * Ví dụ: "The Housemaid" + "2025-12-26" -> "the-housemaid-2025"
     */
    private fun buildTmdbSlug(title: String?, releaseDate: String?): String {
        val base = title?.trim().takeUnless { it.isNullOrEmpty() } ?: "movie"
        val year = releaseDate?.takeIf { it.length >= 4 }?.substring(0, 4)
        val raw = if (year != null) "$base $year" else base
        val slug = raw
            .lowercase(Locale.getDefault())
            .replace("[^a-z0-9\\s]".toRegex(), "")
            .replace("\\s+".toRegex(), "-")
            .trim('-')
        return slug
    }

    /**
     * Hiển thị thông tin chi tiết phim lên UI
     * 
     * @param movie Movie Details object
     */
    @SuppressLint("DefaultLocale", "SetTextI18n")
    private fun displayMovieDetails(movie: com.example.movieapp.Domain.Movies.Details) {
        // Tải ảnh poster
        Glide.with(this)
            .load(ApiUtils.getBackdropUrl(movie.backdrop_path))
            .placeholder(R.drawable.ic_launcher_background)
            .into(binding.imgPosterBig)
        
        Glide.with(this)
            .load(ApiUtils.getImageUrl(movie.poster_path))
            .placeholder(R.drawable.ic_launcher_background)
            .into(binding.imgPosterNormal)

        // Hiển thị thông tin phim
        binding.txtMovieName.text = movie.title
        binding.txtMovieRate.text = String.format("%.1f", movie.vote_average)
        binding.txtMovieTime.text = "${movie.runtime} phút"
        
        // Định dạng date
        try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val date = inputFormat.parse(movie.release_date)
            binding.txtMovieDate.text = date?.let { outputFormat.format(it) } ?: movie.release_date
        } catch (e: Exception) {
            binding.txtMovieDate.text = movie.release_date
        }
        
        binding.txtMovieSummaryInfo.text = movie.overview
        

        val genresText = movie.genres.joinToString(", ") { it.name }
        binding.txtMovieActorInfo.text = if (genresText.isNotEmpty()) "Thể loại: $genresText" else "Không có thông tin"
    }


}
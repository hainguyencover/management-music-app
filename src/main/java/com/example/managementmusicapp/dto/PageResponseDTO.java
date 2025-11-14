package com.example.managementmusicapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponseDTO<T> {

    // Danh sách nội dung của trang hiện tại (ví dụ: List<SongDTO>)
    private List<T> content;

    // Thông tin phân trang
    private int pageNo;        // Số trang hiện tại (bắt đầu từ 0)
    private int pageSize;      // Kích thước trang
    private long totalElements; // Tổng số phần tử
    private int totalPages;    // Tổng số trang
    private boolean last;        // Đây có phải trang cuối không?
}

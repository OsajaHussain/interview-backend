package com.interviewplanner.interview_backend.algo;

public class BinarySearch {
    // sorted array mein number ki jagah (index) batata hai, nahi mila to -1
    public static int search(int[] arr, int target) {
        int low = 0, high = arr.length - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            if (arr[mid] == target) return mid;
            if (target < arr[mid]) high = mid - 1;
            else low = mid + 1;
        }
        return -1;
    }
}
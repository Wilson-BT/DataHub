package com.dpline.api.study;

import java.util.LinkedList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 滑动窗口的最大值
 */
public class SlideWindowMaxValue {

    public static void main(String[] args) {
        int[] nums = {1,3,-1,-3,5,3,6,7};
        int k = 3;
        int[] result = maxSlidingWindow(nums, k);
        thenApply();
    }

    private static int[] maxSlidingWindow(int[] nums, int k) {
        // 数组长度 和 窗口k的大小不为0
        if(nums.length == 0 || k == 0){
            return new int[0];
        }
        LinkedList<Integer> deque = new LinkedList<>();
        int [] res = new int[nums.length - k + 1];
        // 未形成窗口之前
        for(int i=0;i<k;i++){
            // 如果队尾的值小于当前值，则移除队尾,一直移除，直到队尾的值大于当前值为止
            while(!deque.isEmpty() && deque.peekLast() < nums[i]){
                deque.removeLast();
            }
            deque.addLast(nums[i]);
        }
        // 形成一个窗口之后，那么队列中的头就是当前窗口的最大值
        res[0] = deque.peekFirst();
        //形成窗口后
        for(int i = k; i< nums.length;i++){
            // 如果头元素在外部窗口，则移除头元素
            if(deque.peekFirst() == nums[i-k]){
                deque.removeFirst();
            }
            // 如果队尾的值小于当前值，则移除队尾,一直移除，直到队尾的值大于当前值为止
            while(!deque.isEmpty() && deque.peekLast() < nums[i]){
                deque.removeLast();
            }
            deque.addLast(nums[i]);
            res[i-k+1] = deque.peekFirst();
        }
        return res;
    }


    public static void thenApply() {
        ExecutorService executorService = Executors.newFixedThreadPool(10);
        CompletableFuture<Void> cf = CompletableFuture.runAsync(() -> {
            try {
                  Thread.sleep(2000);
            } catch (Exception e) {
                e.printStackTrace();
            }
            System.out.println("runAsync " + Thread.currentThread().getName());
        });
//        cf.thenRunAsync(() -> {
//            System.out.println("ddddd");
//        });
//        cf.thenRun(() -> {
//            System.out.println("ddddsd");
//        });
//        cf.thenRun(() -> {
//            System.out.println(Thread.currentThread());
//            System.out.println("dddaewdd");
//        });
    }
}

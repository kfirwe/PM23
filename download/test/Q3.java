package test;

import java.util.List;
import java.util.Random;

public class Q3 {

    public static int goodCalc(List<Integer> arr){
        int n = arr.size();
        int k = n / 2; // median index (0-based), since n is odd
        int[] a = new int[n];
        for(int i=0;i<n;i++) a[i] = arr.get(i);

        // Quickselect (iterative) with randomized pivots
        int lo = 0, hi = n - 1;
        Random rnd = new Random(1234567); // fixed seed for determinism

        while (lo <= hi){
            int pivotIndex = lo + rnd.nextInt(hi - lo + 1);
            int pivot = a[pivotIndex];
            // 3-way partition
            int i = lo, lt = lo, gt = hi;
            while(i <= gt){
                if(a[i] < pivot){
                    int tmp = a[lt]; a[lt] = a[i]; a[i] = tmp;
                    lt++; i++;
                }else if(a[i] > pivot){
                    int tmp = a[gt]; a[gt] = a[i]; a[i] = tmp;
                    gt--;
                }else{
                    i++;
                }
            }
            // Now [lo..lt-1] < pivot, [lt..gt] == pivot, [gt+1..hi] > pivot
            if(k < lt){
                hi = lt - 1;
            }else if(k > gt){
                lo = gt + 1;
            }else{
                return pivot; // k in the equals range -> pivot is the median
            }
        }
        // Should never reach here for valid input
        return a[k];
    }
}

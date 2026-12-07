#include <bits/stdc++.h>
using namespace std;

/*
 * Complete the 'findMinimumSum' function below.
 *
 * The function is expected to return a LONG_INTEGER.
 * The function accepts INTEGER_ARRAY power as parameter.
 */

long long findMinimumSum(vector<int>& power) {
    int n = power.size();
    if (n == 0) return 0;

    vector<long long> b(n);
    b[0] = power[0];
    for (int i = 1; i < n; i++) {
        b[i] = max(b[i-1], (long long)power[i]);
    }

    long long cost = 0;
    long long prevD = 0;
    for (int i = 0; i < n; i++) {
        long long d = b[i] - (long long)power[i];
        cost += max(0LL, d - prevD);
        prevD = d;
    }
    return cost;
}

int main() {
    // Sample Case 0 (from screenshot)
    {
        vector<int> power = {3, 2, 1};
        cout << "Sample 0: " << findMinimumSum(power) << " (Expected: 2)" << endl;
    }

    // Example from problem statement
    {
        vector<int> power = {3, 4, 1, 6, 2};
        cout << "Example: " << findMinimumSum(power) << " (Expected: 7)" << endl;
    }

    // Edge case: single element
    {
        vector<int> power = {5};
        cout << "Single element: " << findMinimumSum(power) << " (Expected: 0)" << endl;
    }

    // Edge case: already non-decreasing
    {
        vector<int> power = {1, 2, 3, 4, 5};
        cout << "Already sorted: " << findMinimumSum(power) << " (Expected: 0)" << endl;
    }

    // Edge case: strictly decreasing, larger
    {
        vector<int> power = {5, 4, 3, 2, 1};
        cout << "Strictly decreasing: " << findMinimumSum(power) << endl;
    }

    // Custom test: alternating pattern
    {
        vector<int> power = {5, 1, 5, 1, 5};
        cout << "Alternating: " << findMinimumSum(power) << endl;
    }

    return 0;
}
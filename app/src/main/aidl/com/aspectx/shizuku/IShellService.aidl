package com.aspectx.shizuku;

interface IShellService {
    void destroy() = 16777114; // reserved by Shizuku
    android.os.Bundle run(int commandId) = 1;
}

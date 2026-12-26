#include <windows.h>
#include <wchar.h>

static WCHAR path[32768];
static WCHAR command[32768];

int WINAPI wWinMain(HINSTANCE instance, HINSTANCE previous, PWSTR args, int show) {
    DWORD length = GetModuleFileNameW(NULL, path, ARRAYSIZE(path));
    if (!length || length >= ARRAYSIZE(path)) return 1;
    WCHAR *name = wcsrchr(path, L'\\');
    if (!name || name - path + ARRAYSIZE(L"\\pixelGram-runtime.exe") > ARRAYSIZE(path)) return 1;
    wcscpy(name + 1, L"pixelGram-runtime.exe");
    int count = swprintf(command, ARRAYSIZE(command), L"\"%ls\" %ls", path, args);
    if (count < 0 || count >= ARRAYSIZE(command)) return 1;
    STARTUPINFOW startup = { .cb = sizeof(STARTUPINFOW) };
    PROCESS_INFORMATION process = {0};
    if (!CreateProcessW(path, command, NULL, NULL, FALSE, 0, NULL, NULL, &startup, &process)) {
        MessageBoxW(NULL, L"Could not start the bundled runtime. Windows 11 on Arm with x64 emulation is required.", L"pixelGram", MB_ICONERROR);
        return 1;
    }
    CloseHandle(process.hThread);
    CloseHandle(process.hProcess);
    return 0;
}

// Anubidya BioKit for Windows: unpacks the bundled page and opens it in its own window.
package main

import (
	_ "embed"
	"net/url"
	"os"
	"os/exec"
	"path/filepath"
	"syscall"
	"unsafe"
)

//go:embed index.html
var page []byte

func fail(msg string) {
	text, _ := syscall.UTF16PtrFromString(msg)
	title, _ := syscall.UTF16PtrFromString("Anubidya BioKit")
	syscall.NewLazyDLL("user32.dll").NewProc("MessageBoxW").Call(0, uintptr(unsafe.Pointer(text)), uintptr(unsafe.Pointer(title)), 0x10)
	os.Exit(1)
}

func main() {
	cache, err := os.UserCacheDir() // %LocalAppData%
	if err != nil {
		fail("Could not find your app data folder.")
	}
	dir := filepath.Join(cache, "AnubidyaBioKit")
	file := filepath.Join(dir, "index.html")
	if err := os.MkdirAll(dir, 0o755); err != nil {
		fail("Could not create " + dir)
	}
	if err := os.WriteFile(file, page, 0o644); err != nil {
		fail("Could not write " + file)
	}
	address := (&url.URL{Scheme: "file", Path: "/" + filepath.ToSlash(file)}).String()

	// Edge ships with Windows 10 and 11; app mode gives a window without browser bars.
	roots := []string{os.Getenv("ProgramFiles(x86)"), os.Getenv("ProgramFiles"), os.Getenv("LocalAppData")}
	for _, app := range []string{`Microsoft\Edge\Application\msedge.exe`, `Google\Chrome\Application\chrome.exe`} {
		for _, root := range roots {
			exe := filepath.Join(root, app)
			if _, err := os.Stat(exe); root != "" && err == nil {
				if exec.Command(exe, "--app="+address, "--window-size=1100,850").Start() == nil {
					return
				}
			}
		}
	}
	if exec.Command("rundll32", "url.dll,FileProtocolHandler", file).Start() != nil {
		fail("No web browser was found. Open this file yourself:\n" + file)
	}
}

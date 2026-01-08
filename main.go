package main

import (
	"fmt"
	"os"
	"runtime"
)

var (
	Version = "development"
)

func main() {
	fmt.Printf("Pipeline App\n")
	fmt.Printf("Version: %s\n", Version)
	fmt.Printf("OS: %s\n", runtime.GOOS)
	fmt.Printf("Architecture: %s\n", runtime.GOARCH)
	fmt.Printf("Go Version: %s\n", runtime.Version())
	
	if len(os.Args) > 1 {
		fmt.Printf("Arguments: %v\n", os.Args[1:])
	}
	
	fmt.Println("\nApplication started successfully!")
}


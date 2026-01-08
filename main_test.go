package main

import (
	"runtime"
	"testing"
)

func TestVersion(t *testing.T) {
	if Version == "" {
		t.Error("Version should not be empty")
	}
}

func TestRuntimeInfo(t *testing.T) {
	os := runtime.GOOS
	arch := runtime.GOARCH
	
	if os == "" {
		t.Error("OS should not be empty")
	}
	
	if arch == "" {
		t.Error("Architecture should not be empty")
	}
	
	t.Logf("Running on %s/%s", os, arch)
}

func TestGoVersion(t *testing.T) {
	version := runtime.Version()
	if version == "" {
		t.Error("Go version should not be empty")
	}
	t.Logf("Go version: %s", version)
}


import { describe, expect, it } from "vitest";
import { audiusStreamUrl, artworkUrls, formatDuration } from "./audius";

describe("Audius provider helpers", () => {
  it("builds a stream URL with the app name", () => {
    const url = new URL(audiusStreamUrl("track_123"));
    expect(url.pathname).toBe("/v1/tracks/track_123/stream");
    expect(url.searchParams.get("app_name")).toBe("nuvora_desktop");
  });

  it("rejects malformed track identifiers", () => {
    expect(() => audiusStreamUrl("../secret")).toThrow("Invalid Audius track identifier");
  });

  it("formats duration safely", () => {
    expect(formatDuration(125)).toBe("2:05");
    expect(formatDuration(undefined)).toBe("--:--");
  });
});

describe("Audius artwork fallbacks", () => {
  it("returns distinct HTTPS artwork URLs in preferred resolution order", () => {
    expect(artworkUrls({
      id: "track_123",
      title: "Test",
      artwork: {
        "480x480": "https://cdn.example/480.jpg",
        "150x150": "https://cdn.example/150.jpg",
        "1000x1000": "https://cdn.example/1000.jpg",
      },
    })).toEqual([
      "https://cdn.example/480.jpg",
      "https://cdn.example/150.jpg",
      "https://cdn.example/1000.jpg",
    ]);
  });

  it("ignores invalid and duplicate artwork URLs", () => {
    expect(artworkUrls({
      id: "track_123",
      title: "Test",
      artwork: {
        "480x480": "http://insecure.example/cover.jpg",
        "150x150": "https://cdn.example/cover.jpg",
        "1000x1000": "https://cdn.example/cover.jpg",
      },
    })).toEqual(["https://cdn.example/cover.jpg"]);
  });
});

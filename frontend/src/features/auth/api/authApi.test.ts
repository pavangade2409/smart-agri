import { beforeEach, describe, expect, it, vi } from "vitest";
import { authApi } from "./authApi";
import { httpClient } from "../../../api/httpClient";

vi.mock("../../../api/httpClient", () => ({
  httpClient: {
    post: vi.fn(),
  },
}));

const postMock = vi.mocked(httpClient.post);

describe("authApi", () => {
  beforeEach(() => {
    postMock.mockReset();
  });

  it("logs in and returns login response data", async () => {
    postMock.mockResolvedValue({
      data: {
        success: true,
        message: "Login successful",
        data: {
          accessToken: "token",
          tokenType: "Bearer",
          expiresIn: 3600,
          userId: 42,
          email: "farmer@example.com",
          role: "FARMER",
        },
      },
    });

    await expect(
      authApi.login({
        email: "farmer@example.com",
        password: "Password1!",
      })
    ).resolves.toMatchObject({
      accessToken: "token",
      userId: 42,
      role: "FARMER",
    });

    expect(postMock).toHaveBeenCalledWith("/api/auth/login", {
      email: "farmer@example.com",
      password: "Password1!",
    });
  });

  it("sends registration OTP to the registration endpoint", async () => {
    postMock.mockResolvedValue({
      data: { success: true, message: "Verification code sent" },
    });

    await authApi.sendRegistrationOtp({ phone: "9876543210" });

    expect(postMock).toHaveBeenCalledWith(
      "/api/auth/otp/register/send",
      { phone: "9876543210" }
    );
  });

  it("returns OTP verification response data", async () => {
    postMock.mockResolvedValue({
      data: {
        success: true,
        message: "Login successful",
        data: {
          accessToken: "otp-token",
          tokenType: "Bearer",
          expiresIn: 3600,
          userId: 42,
          email: "9876543210",
          role: "FARMER",
        },
      },
    });

    await expect(
      authApi.verifyOtp({ phone: "9876543210", otp: "123456" })
    ).resolves.toMatchObject({ accessToken: "otp-token" });
  });
});

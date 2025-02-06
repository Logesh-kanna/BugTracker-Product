package com.project.BugTracker.wrapper;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class CachedBodyHttpServletRequestWrapper extends HttpServletRequestWrapper {

	private final byte[] cachedBody;

	public CachedBodyHttpServletRequestWrapper(HttpServletRequest request) throws IOException {
		super(request);
		// Cache the body as a byte array
		this.cachedBody = getRequestBody(request).getBytes(StandardCharsets.UTF_8);
	}

	// Read the body and cache it
	private String getRequestBody(HttpServletRequest request) throws IOException {
		StringBuilder stringBuilder = new StringBuilder();
		try (InputStream inputStream = request.getInputStream()) {
			int bytesRead;
			byte[] buffer = new byte[1024];
			while ((bytesRead = inputStream.read(buffer)) != -1) {
				stringBuilder.append(new String(buffer, 0, bytesRead, StandardCharsets.UTF_8));
			}
		}
		return stringBuilder.toString();
	}

	// Override getReader to return a BufferedReader from the cached byte array
	@Override
	public BufferedReader getReader() throws IOException {
		return new BufferedReader(new InputStreamReader(new ByteArrayInputStream(cachedBody), StandardCharsets.UTF_8));
	}

	// Override getInputStream to return a custom ServletInputStream that reads from
	// the cached byte array
	@Override
	public ServletInputStream getInputStream() throws IOException {
		return new CachedBodyServletInputStream(cachedBody);
	}

	// Optional: allow access to the cached body as a String (useful for
	// logging/debugging)
	public String getBody() {
		return new String(this.cachedBody, StandardCharsets.UTF_8);
	}

	// Custom ServletInputStream to read from cached byte array
	private static class CachedBodyServletInputStream extends ServletInputStream {

		private final ByteArrayInputStream byteArrayInputStream;

		public CachedBodyServletInputStream(byte[] cachedBody) {
			this.byteArrayInputStream = new ByteArrayInputStream(cachedBody);
		}

		@Override
		public int read() throws IOException {
			return byteArrayInputStream.read();
		}

		@Override
		public int read(byte[] b) throws IOException {
			return byteArrayInputStream.read(b);
		}

		@Override
		public int read(byte[] b, int off, int len) throws IOException {
			return byteArrayInputStream.read(b, off, len);
		}

		@Override
		public long skip(long n) throws IOException {
			return byteArrayInputStream.skip(n);
		}

		@Override
		public int available() throws IOException {
			return byteArrayInputStream.available();
		}

		@Override
		public void close() throws IOException {
			byteArrayInputStream.close();
		}

		@Override
		public boolean isFinished() {
			// TODO Auto-generated method stub
			return false;
		}

		@Override
		public boolean isReady() {
			// TODO Auto-generated method stub
			return false;
		}

		@Override
		public void setReadListener(ReadListener listener) {
			// TODO Auto-generated method stub

		}
	}
}

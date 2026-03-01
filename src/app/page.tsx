import Link from "next/link";

export default function Home() {
  return (
    <main className="min-h-screen bg-neutral-900 text-white">
      <div className="max-w-4xl mx-auto px-4 py-16">
        <header className="text-center mb-16">
          <h1 className="text-5xl font-bold mb-4 bg-gradient-to-r from-blue-400 to-purple-600 bg-clip-text text-transparent">
            DeepStudy Browser
          </h1>
          <p className="text-xl text-neutral-400">
            A privacy-focused Android web browser with Tor integration
          </p>
        </header>

        <section className="grid md:grid-cols-2 gap-8 mb-16">
          <div className="bg-neutral-800 rounded-xl p-6 border border-neutral-700">
            <h2 className="text-2xl font-semibold mb-4 text-blue-400">Web Version</h2>
            <p className="text-neutral-400 mb-4">
              Browse the web with our modern Next.js web application.
            </p>
            <div className="space-y-2 text-sm">
              <p>✅ Modern responsive design</p>
              <p>✅ Fast page loading</p>
              <p>✅ Dark mode support</p>
            </div>
          </div>

          <div className="bg-neutral-800 rounded-xl p-6 border border-neutral-700">
            <h2 className="text-2xl font-semibold mb-4 text-purple-400">Android App</h2>
            <p className="text-neutral-400 mb-4">
              Download our Android app for the full private browsing experience.
            </p>
            <div className="space-y-2 text-sm">
              <p>🔒 Tor network integration</p>
              <p>📚 Bookmark management</p>
              <p>⬇️ Download manager</p>
            </div>
          </div>
        </section>

        <section className="bg-neutral-800 rounded-xl p-8 border border-neutral-700 mb-16">
          <h2 className="text-2xl font-semibold mb-6 text-center">Features</h2>
          <div className="grid md:grid-cols-3 gap-6">
            <div className="text-center">
              <div className="text-3xl mb-2">🔒</div>
              <h3 className="font-semibold mb-2">Privacy First</h3>
              <p className="text-sm text-neutral-400">
                Browse anonymously with Tor network support
              </p>
            </div>
            <div className="text-center">
              <div className="text-3xl mb-2">⚡</div>
              <h3 className="font-semibold mb-2">Fast & Secure</h3>
              <p className="text-sm text-neutral-400">
                Built with modern Android technologies
              </p>
            </div>
            <div className="text-center">
              <div className="text-3xl mb-2">📱</div>
              <h3 className="font-semibold mb-2">Cross Platform</h3>
              <p className="text-sm text-neutral-400">
                Available on web and mobile
              </p>
            </div>
          </div>
        </section>

        <section className="text-center">
          <h2 className="text-2xl font-semibold mb-6">Get Started</h2>
          <div className="flex flex-col sm:flex-row gap-4 justify-center">
            <a
              href="https://github.com/deepstudy/browser/releases/latest/download/app-debug.apk"
              className="px-8 py-3 bg-blue-600 hover:bg-blue-700 rounded-lg font-semibold transition-colors"
            >
              Download Android App
            </a>
            <a
              href="https://github.com/deepstudy/browser"
              className="px-8 py-3 bg-neutral-700 hover:bg-neutral-600 rounded-lg font-semibold transition-colors"
            >
              View on GitHub
            </a>
          </div>
        </section>

        <footer className="mt-16 text-center text-neutral-500 text-sm">
          <p>© 2026 DeepStudy Browser. All rights reserved.</p>
        </footer>
      </div>
    </main>
  );
}

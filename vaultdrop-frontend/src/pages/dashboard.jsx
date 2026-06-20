import { useState } from "react";
import { createSecret, logout } from "../service/api";
import toast from "react-hot-toast";

export default function Dashboard() {
  const [content, setContent] = useState("");
  const [expiryHours, setExpiryHours] = useState(24);
  const [loading, setLoading] = useState(false);
  const [createdLink, setCreatedLink] = useState("");
  const [copied, setCopied] = useState(false);

  const username = localStorage.getItem("username") || "Agent";

  const handleCreate = async (e) => {
    e.preventDefault();
    if (!content.trim()) {
      return toast.error("Please enter a secret message");
    }

    setLoading(true);
    try {
      const data = await createSecret(content, expiryHours);

      const frontendLink = `${window.location.origin}/secret/${data.secretKey}`;
      setCreatedLink(frontendLink);
      toast.success("Secret encrypted and stored!");
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to create secret. Try again.");
    } finally {
      setLoading(false);
    }
  };

  const copyToClipboard = async () => {
    try {
      await navigator.clipboard.writeText(createdLink);
      setCopied(true);
      toast.success("Copied to clipboard!");
      setTimeout(() => setCopied(false), 2000);
    } catch (err) {
      toast.error("Failed to copy link");
    }
  };

  const resetForm = () => {
    setContent("");
    setCreatedLink("");
    setCopied(false);
  };

  return (
    <div className="min-h-screen flex flex-col">
      {/* Top Navbar */}
      <header className="border-b border-white/5 bg-gray-950/40 backdrop-blur-md px-6 py-4 flex items-center justify-between z-20">
        <div className="flex items-center gap-3">
          <div className="w-9 h-9 rounded-lg bg-violet-600/10 border border-violet-500/30 flex items-center justify-center text-violet-400">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" strokeWidth="2.5" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
            </svg>
          </div>
          <span className="font-bold tracking-wider text-xl bg-gradient-to-r from-violet-400 to-fuchsia-400 bg-clip-text text-transparent">
            VaultDrop
          </span>
        </div>

        <div className="flex items-center gap-4">
          <div className="flex items-center gap-2 border-r border-white/10 pr-4">
            <span className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></span>
            <span className="text-sm font-medium text-gray-300">Logged in as <strong className="text-white font-bold">{username}</strong></span>
          </div>
          <button 
            onClick={logout}
            className="cursor-pointer text-xs font-semibold text-gray-400 hover:text-red-400 border border-white/10 hover:border-red-500/30 px-3 py-1.5 rounded-lg transition-all duration-300 bg-white/5 hover:bg-red-500/10"
          >
            Sign Out
          </button>
        </div>
      </header>

      {/* Main Workspace */}
      <main className="flex-grow flex items-center justify-center p-6 z-10">
        <div className="w-full max-w-2xl glass-panel p-8 rounded-2xl relative overflow-hidden">
          {/* Top border neon line */}
          <div className="absolute top-0 left-0 right-0 h-1 bg-gradient-to-r from-violet-500 to-fuchsia-500"></div>

          {!createdLink ? (
            <form onSubmit={handleCreate} className="space-y-6">
              <div>
                <div className="flex items-center justify-between mb-2">
                  <h2 className="text-xl font-bold text-gray-200">Encrypt a Secret</h2>
                  <span className="text-xs text-gray-500 font-semibold">{content.length}/10,000 chars</span>
                </div>
                <textarea
                  value={content}
                  onChange={(e) => setContent(e.target.value.slice(0, 10000))}
                  placeholder="Paste your sensitive data, passwords, API keys, or text here... It can only be read ONCE."
                  className="w-full h-48 px-4 py-3 rounded-xl glass-input placeholder-gray-600 focus:outline-none resize-none font-mono text-sm leading-relaxed"
                  required
                />
              </div>

              {/* Expiry Selector */}
              <div className="space-y-3">
                <div className="flex justify-between items-center">
                  <label className="text-xs font-bold text-gray-400 uppercase tracking-wider">Vault Life Time (Expiry)</label>
                  <span className="text-sm font-extrabold text-violet-400 bg-violet-500/10 border border-violet-500/20 px-2 py-0.5 rounded-md">
                    {expiryHours === 168 ? "7 Days (Max)" : expiryHours === 24 ? "24 Hours (1 Day)" : `${expiryHours} Hours`}
                  </span>
                </div>
                
                {/* Presets Grid */}
                <div className="grid grid-cols-5 gap-2">
                  {[1, 4, 12, 24, 168].map((hours) => (
                    <button
                      key={hours}
                      type="button"
                      onClick={() => setExpiryHours(hours)}
                      className={`cursor-pointer text-xs font-bold py-2.5 rounded-lg border transition-all duration-200 ${
                        expiryHours === hours
                          ? "bg-violet-600/20 border-violet-500 text-violet-300"
                          : "bg-white/5 border-white/5 text-gray-400 hover:bg-white/10"
                      }`}
                    >
                      {hours === 168 ? "7 Days" : hours === 24 ? "1 Day" : `${hours}h`}
                    </button>
                  ))}
                </div>

                {/* Custom Slider */}
                <div className="pt-2 flex items-center gap-4">
                  <span className="text-xs text-gray-500 font-medium">1 Hour</span>
                  <input 
                    type="range" 
                    min="1" 
                    max="168" 
                    value={expiryHours}
                    onChange={(e) => setExpiryHours(parseInt(e.target.value))}
                    className="flex-grow accent-violet-500 h-1.5 bg-gray-950 rounded-lg appearance-none cursor-pointer"
                  />
                  <span className="text-xs text-gray-500 font-medium">168 Hours</span>
                </div>
              </div>

              <button
                type="submit"
                disabled={loading}
                className="w-full cursor-pointer bg-gradient-to-r from-violet-600 to-fuchsia-600 hover:from-violet-500 hover:to-fuchsia-500 text-white font-semibold py-4 rounded-xl transition-all duration-300 transform active:scale-[0.98] shadow-lg shadow-violet-500/20 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
              >
                {loading ? (
                  <>
                    <span className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin"></span>
                    <span>Encrypting payload...</span>
                  </>
                ) : (
                  <>
                    <svg className="w-5 h-5" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" d="M8 11V7a4 4 0 118 0m-4 8v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2z" />
                    </svg>
                    <span>Securely Encrypt and Drop</span>
                  </>
                )}
              </button>
            </form>
          ) : (
            <div className="space-y-6 text-center py-4">
              <div className="inline-flex items-center justify-center w-16 h-16 rounded-full bg-violet-600/10 border border-violet-500/20 text-violet-400 mb-2">
                <svg className="w-8 h-8 animate-pulse" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
                </svg>
              </div>

              <h2 className="text-2xl font-bold text-gray-200">Secret Encryption Complete</h2>
              <p className="text-gray-400 max-w-md mx-auto text-sm">
                Share this secure link with your recipient. **The secret can only be decrypted once**, and will self-destruct if not viewed before the expiration.
              </p>

              {/* Link Box */}
              <div className="relative mt-6 flex items-center justify-between glass-input rounded-xl px-4 py-3 border border-violet-500/30">
                <span className="text-sm font-mono truncate text-gray-300 text-left select-all pr-4 flex-grow">
                  {createdLink}
                </span>
                
                <button
                  onClick={copyToClipboard}
                  className="cursor-pointer bg-violet-600 hover:bg-violet-500 text-white px-4 py-2 rounded-lg text-xs font-bold transition-all shrink-0 flex items-center gap-1.5 shadow-md shadow-violet-600/20 active:scale-95"
                >
                  {copied ? (
                    <>
                      <svg className="w-3.5 h-3.5" fill="none" stroke="currentColor" strokeWidth="2.5" viewBox="0 0 24 24">
                        <path strokeLinecap="round" strokeLinejoin="round" d="M5 13l4 4L19 7" />
                      </svg>
                      <span>Copied!</span>
                    </>
                  ) : (
                    <>
                      <svg className="w-3.5 h-3.5" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24">
                        <path strokeLinecap="round" strokeLinejoin="round" d="M8 5H6a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2v-1M8 5a2 2 0 002 2h2a2 2 0 002-2M8 5a2 2 0 002 2h2a2 2 0 002-2M8 5a2 2 0 012-2h2a2 2 0 012 2m0 0h2a2 2 0 012 2v3m2 4H10m0 0l3-3m-3 3l3 3" />
                      </svg>
                      <span>Copy</span>
                    </>
                  )}
                </button>
              </div>

              <div className="pt-4">
                <button
                  onClick={resetForm}
                  className="cursor-pointer text-xs font-semibold text-gray-500 hover:text-violet-400 transition-colors"
                >
                  Encrypt another secret
                </button>
              </div>
            </div>
          )}
        </div>
      </main>

      <footer className="py-6 border-t border-white/5 text-center text-xs text-gray-600 z-20">
        VaultDrop &bull; Secure Cryptographic Delivery Protocol &bull; Powered by TSR
      </footer>
    </div>
  );
}

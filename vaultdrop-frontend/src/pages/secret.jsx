import { useState } from "react";
import { useParams, Link } from "react-router-dom";
import { viewSecret, logout } from "../service/api";
import toast from "react-hot-toast";

export default function Secret() {
  const { key } = useParams();
  const [state, setState] = useState("ready"); // 'ready' | 'loading' | 'revealed' | 'error'
  const [content, setContent] = useState("");
  const [copied, setCopied] = useState(false);

  const handleReveal = async () => {
    setState("loading");
    try {
      const decryptedText = await viewSecret(key);
      setContent(decryptedText);
      setState("revealed");
      toast.success("Secret decrypted successfully!");
    } catch (err) {
      console.error(err);
      setState("error");
      toast.error("Decryption failed. The secret may have expired or been viewed already.");
    }
  };

  const copyToClipboard = async () => {
    try {
      await navigator.clipboard.writeText(content);
      setCopied(true);
      toast.success("Copied to clipboard!");
      setTimeout(() => setCopied(false), 2000);
    } catch (err) {
      toast.error("Failed to copy secret content");
    }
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
          <Link to="/dashboard" className="font-bold tracking-wider text-xl bg-gradient-to-r from-violet-400 to-fuchsia-400 bg-clip-text text-transparent hover:opacity-80 transition-opacity">
            VaultDrop
          </Link>
        </div>

        <div className="flex items-center gap-4">
          <Link
            to="/dashboard"
            className="text-xs font-semibold text-violet-400 hover:text-violet-300 border border-violet-500/20 hover:border-violet-500/40 px-3 py-1.5 rounded-lg bg-violet-500/5 hover:bg-violet-500/10 transition-all"
          >
            Go to Dashboard
          </Link>
          <button 
            onClick={logout}
            className="cursor-pointer text-xs font-semibold text-gray-400 hover:text-red-400 border border-white/10 hover:border-red-500/30 px-3 py-1.5 rounded-lg transition-all duration-300 bg-white/5 hover:bg-red-500/10"
          >
            Sign Out
          </button>
        </div>
      </header>

      {/* Main Container */}
      <main className="flex-grow flex items-center justify-center p-6 z-10">
        <div className="w-full max-w-2xl glass-panel p-8 rounded-2xl relative overflow-hidden">
          {/* Top border style indicator */}
          <div className={`absolute top-0 left-0 right-0 h-1 transition-colors duration-300 ${
            state === 'error' ? 'bg-red-500' : state === 'revealed' ? 'bg-emerald-500' : 'bg-amber-500'
          }`}></div>

          {state === "ready" && (
            <div className="space-y-6 text-center py-4">
              <div className="inline-flex items-center justify-center w-16 h-16 rounded-full bg-amber-500/10 border border-amber-500/20 text-amber-400 mb-2 animate-bounce">
                <svg className="w-8 h-8" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
                </svg>
              </div>

              <h2 className="text-2xl font-bold text-gray-200">One-Time Secret Incoming</h2>
              
              <div className="max-w-md mx-auto bg-amber-500/5 border border-amber-500/20 p-4 rounded-xl text-left space-y-2">
                <span className="text-xs font-bold text-amber-400 uppercase tracking-wider block">Security Warning:</span>
                <p className="text-xs text-gray-400 leading-relaxed font-medium">
                  This secret is configured to **self-destruct after a single view**. Once you reveal the secret, refreshing or navigating away will prevent you from accessing it again.
                </p>
              </div>

              <button
                onClick={handleReveal}
                className="w-full cursor-pointer bg-gradient-to-r from-amber-600 to-orange-600 hover:from-amber-500 hover:to-orange-500 text-white font-semibold py-4 rounded-xl transition-all duration-300 transform active:scale-[0.98] shadow-lg shadow-amber-500/20 flex items-center justify-center gap-2"
              >
                <svg className="w-5 h-5" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                  <path strokeLinecap="round" strokeLinejoin="round" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                </svg>
                <span>Reveal Secret Content</span>
              </button>
            </div>
          )}

          {state === "loading" && (
            <div className="py-12 flex flex-col items-center justify-center space-y-4">
              <span className="w-12 h-12 border-4 border-violet-500 border-t-transparent rounded-full animate-spin"></span>
              <p className="text-sm font-semibold text-gray-400">Decrypting secure key payload...</p>
            </div>
          )}

          {state === "revealed" && (
            <div className="space-y-6">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <span className="w-2.5 h-2.5 rounded-full bg-emerald-500 animate-ping"></span>
                  <h2 className="text-xl font-bold text-gray-200">Decrypted Content</h2>
                </div>
                <span className="text-xs text-rose-400 font-bold uppercase tracking-wider bg-rose-500/10 border border-rose-500/20 px-2 py-0.5 rounded">
                  Destroyed on Server
                </span>
              </div>

              <div className="relative">
                <pre className="w-full min-h-[200px] max-h-[400px] overflow-auto p-5 rounded-xl bg-gray-950/80 border border-emerald-500/20 font-mono text-sm leading-relaxed text-emerald-400 whitespace-pre-wrap select-all text-left">
                  {content}
                </pre>
              </div>

              <div className="flex gap-3">
                <button
                  onClick={copyToClipboard}
                  className="flex-grow cursor-pointer bg-gradient-to-r from-emerald-600 to-teal-600 hover:from-emerald-500 hover:to-teal-500 text-white font-semibold py-3.5 rounded-xl transition-all duration-300 transform active:scale-[0.98] shadow-lg shadow-emerald-500/20 flex items-center justify-center gap-2"
                >
                  {copied ? (
                    <>
                      <svg className="w-5 h-5" fill="none" stroke="currentColor" strokeWidth="2.5" viewBox="0 0 24 24">
                        <path strokeLinecap="round" strokeLinejoin="round" d="M5 13l4 4L19 7" />
                      </svg>
                      <span>Copied!</span>
                    </>
                  ) : (
                    <>
                      <svg className="w-5 h-5" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24">
                        <path strokeLinecap="round" strokeLinejoin="round" d="M8 5H6a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2v-1M8 5a2 2 0 002 2h2a2 2 0 002-2M8 5a2 2 0 002-2M8 5a2 2 0 012-2h2a2 2 0 012 2m0 0h2a2 2 0 012 2v3m2 4H10m0 0l3-3m-3 3l3 3" />
                      </svg>
                      <span>Copy Content</span>
                    </>
                  )}
                </button>
                <Link
                  to="/dashboard"
                  className="bg-white/5 hover:bg-white/10 border border-white/10 hover:border-white/20 text-gray-300 font-semibold px-6 py-3.5 rounded-xl transition-all flex items-center justify-center text-sm"
                >
                  Dashboard
                </Link>
              </div>
            </div>
          )}

          {state === "error" && (
            <div className="space-y-6 text-center py-4">
              <div className="inline-flex items-center justify-center w-16 h-16 rounded-full bg-red-500/10 border border-red-500/20 text-red-400 mb-2">
                <svg className="w-8 h-8" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
                </svg>
              </div>

              <h2 className="text-2xl font-bold text-gray-200">Secret Expired or Already Viewed</h2>
              <p className="text-gray-400 max-w-md mx-auto text-sm leading-relaxed">
                The requested key has either expired or has already been decrypted and permanently erased from the server.
              </p>

              <div className="pt-4">
                <Link
                  to="/dashboard"
                  className="inline-flex items-center justify-center bg-violet-600 hover:bg-violet-500 text-white font-semibold py-3 px-8 rounded-xl transition-all shadow-lg shadow-violet-500/20"
                >
                  Return to Dashboard
                </Link>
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

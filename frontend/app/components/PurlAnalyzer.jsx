"use client";
import React, { useState } from "react";
import {
  Search,
  Package,
  GitBranch,
  Globe,
  Copy,
  Check,
  AlertCircle,
  Loader2,
  ExternalLink,
  Code2,
  Sparkles,
} from "lucide-react";

const PurlAnalyzer = () => {
  const [purl, setPurl] = useState("");
  const [loading, setLoading] = useState(false);
  const [results, setResults] = useState(null);
  const [error, setError] = useState("");
  const [copied, setCopied] = useState(false);
  const [activeTab, setActiveTab] = useState("formatted");

  const examplePurls = [
    "pkg:maven/org.springframework.boot/spring-boot@3.1.0",
    "pkg:maven/org.apache.commons/commons-lang3@3.12.0",
    "pkg:maven/com.google.guava/guava@31.1-jre",
    "pkg:maven/org.janusgraph/janusgraph-core@1.0.0-rc1",
  ];

  const analyzePurl = async () => {
    if (!purl.trim()) {
      setError("Please enter a PURL to analyze");
      return;
    }

    setLoading(true);
    setError("");
    setResults(null);

    try {
      // Backend API call
      const response = await fetch("http://localhost:8081/api/analyze", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ purl }),
      });

      if (!response.ok) {
        throw new Error(`Server returned ${response.status}`);
      }

      const data = await response.json();
      setResults(data);
    } catch (err) {
      setError(
        "Failed to analyze PURL. Please check the format and try again."
      );
    } finally {
      setLoading(false);
    }
  };

  const copyToClipboard = (text) => {
    navigator.clipboard.writeText(text);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  const getAnalysisIcon = (type) => {
    switch (type) {
      case "PROJECT_URL":
        return <Globe className="w-5 h-5" />;
      case "REPOSITORY_URL":
        return <GitBranch className="w-5 h-5" />;
      case "SOURCE_LOCATION":
        return <Code2 className="w-5 h-5" />;
      default:
        return <Package className="w-5 h-5" />;
    }
  };

  const getAnalysisColor = (type) => {
    switch (type) {
      case "PROJECT_URL":
        return "from-blue-500 to-cyan-500";
      case "REPOSITORY_URL":
        return "from-purple-500 to-pink-500";
      case "SOURCE_LOCATION":
        return "from-green-500 to-emerald-500";
      default:
        return "from-gray-500 to-gray-600";
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-900 via-blue-900 to-purple-900">
      {/* Animated background elements */}
      <div className="absolute inset-0 overflow-hidden">
        <div className="absolute -top-40 -right-40 w-80 h-80 bg-purple-500 rounded-full mix-blend-multiply filter blur-xl opacity-20 animate-pulse"></div>
        <div className="absolute -bottom-40 -left-40 w-80 h-80 bg-blue-500 rounded-full mix-blend-multiply filter blur-xl opacity-20 animate-pulse animation-delay-2000"></div>
        <div className="absolute top-1/2 left-1/2 transform -translate-x-1/2 -translate-y-1/2 w-96 h-96 bg-cyan-500 rounded-full mix-blend-multiply filter blur-xl opacity-10 animate-pulse animation-delay-4000"></div>
      </div>

      <div className="relative z-10 container mx-auto px-4 py-12">
        {/* Header */}
        <div className="text-center mb-12">
          <div className="inline-flex items-center justify-center mb-4">
            <div className="p-3 bg-gradient-to-br from-blue-500 to-purple-600 rounded-2xl shadow-2xl">
              <Package className="w-10 h-10 text-white" />
            </div>
          </div>
          <h1 className="text-5xl font-bold text-white mb-4 bg-clip-text bg-gradient-to-r from-blue-400 to-purple-400">
            PURL Analyzer
          </h1>
          <p className="text-gray-300 text-lg">
            Analyze Maven Package URLs and extract project information instantly
          </p>
        </div>

        {/* Search Section */}
        <div className="max-w-4xl mx-auto mb-8">
          <div className="bg-white/10 backdrop-blur-xl rounded-3xl p-8 shadow-2xl border border-white/20">
            <div className="mb-6">
              <label className="block text-sm font-medium text-gray-200 mb-2">
                Enter Maven PURL
              </label>
              <div className="relative group">
                <input
                  type="text"
                  value={purl}
                  onChange={(e) => setPurl(e.target.value)}
                  onKeyPress={(e) => e.key === "Enter" && analyzePurl()}
                  placeholder="pkg:maven/org.example/artifact@version"
                  className="w-full px-6 py-4 bg-white/10 backdrop-blur border border-white/20 rounded-2xl text-white placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-purple-500 focus:border-transparent transition-all duration-300 group-hover:bg-white/15"
                />
                <button
                  onClick={analyzePurl}
                  disabled={loading}
                  className="absolute right-2 top-1/2 transform -translate-y-1/2 px-6 py-2 bg-gradient-to-r from-purple-500 to-pink-500 text-white rounded-xl font-medium hover:from-purple-600 hover:to-pink-600 focus:outline-none focus:ring-2 focus:ring-purple-500 disabled:opacity-50 disabled:cursor-not-allowed transition-all duration-300 shadow-lg hover:shadow-xl"
                >
                  {loading ? (
                    <Loader2 className="w-5 h-5 animate-spin" />
                  ) : (
                    <Search className="w-5 h-5" />
                  )}
                </button>
              </div>
            </div>

            {/* Example PURLs */}
            <div className="flex flex-wrap gap-2">
              <span className="text-sm text-gray-300">Try:</span>
              {examplePurls.map((example, index) => (
                <button
                  key={index}
                  onClick={() => setPurl(example)}
                  className="text-sm px-3 py-1 bg-white/10 hover:bg-white/20 text-gray-300 rounded-lg transition-all duration-200 hover:scale-105"
                >
                  {example.split("/").pop()}
                </button>
              ))}
            </div>

            {error && (
              <div className="mt-4 p-4 bg-red-500/20 border border-red-500/50 rounded-xl flex items-center gap-3">
                <AlertCircle className="w-5 h-5 text-red-400" />
                <span className="text-red-300">{error}</span>
              </div>
            )}
          </div>
        </div>

        {/* Results Section */}
        {results && (
          <div className="max-w-6xl mx-auto">
            {/* Tabs */}
            <div className="flex gap-2 mb-6">
              <button
                onClick={() => setActiveTab("formatted")}
                className={`px-6 py-3 rounded-xl font-medium transition-all duration-300 ${
                  activeTab === "formatted"
                    ? "bg-gradient-to-r from-purple-500 to-pink-500 text-white shadow-lg"
                    : "bg-white/10 text-gray-300 hover:bg-white/20"
                }`}
              >
                <Sparkles className="w-4 h-4 inline mr-2" />
                Formatted View
              </button>
              <button
                onClick={() => setActiveTab("json")}
                className={`px-6 py-3 rounded-xl font-medium transition-all duration-300 ${
                  activeTab === "json"
                    ? "bg-gradient-to-r from-purple-500 to-pink-500 text-white shadow-lg"
                    : "bg-white/10 text-gray-300 hover:bg-white/20"
                }`}
              >
                <Code2 className="w-4 h-4 inline mr-2" />
                JSON View
              </button>
            </div>

            {activeTab === "formatted" ? (
              <div className="grid gap-6">
                {results.map((analysis, index) => (
                  <div
                    key={index}
                    className="bg-white/10 backdrop-blur-xl rounded-2xl p-6 border border-white/20 hover:bg-white/15 transition-all duration-300 hover:scale-[1.02] hover:shadow-2xl"
                  >
                    <div className="flex items-start justify-between mb-4">
                      <div className="flex items-center gap-3">
                        <div
                          className={`p-2 bg-gradient-to-br ${getAnalysisColor(
                            analysis.analysisType
                          )} rounded-xl shadow-lg`}
                        >
                          {getAnalysisIcon(analysis.analysisType)}
                        </div>
                        <div>
                          <h3 className="text-lg font-semibold text-white">
                            {analysis.analysisType.replace(/_/g, " ")}
                          </h3>
                          <p className="text-sm text-gray-400">
                            Status:{" "}
                            <span className="text-green-400">
                              {analysis.status}
                            </span>
                          </p>
                        </div>
                      </div>
                      <span className="text-xs text-gray-500">
                        {new Date(analysis.timeCreated).toLocaleTimeString()}
                      </span>
                    </div>

                    <div className="space-y-3">
                      {analysis.result.projectUrl && (
                        <div className="flex items-center justify-between p-3 bg-white/5 rounded-xl">
                          <span className="text-gray-300">Project URL:</span>
                          <div className="flex items-center gap-2">
                            <a
                              href={analysis.result.projectUrl}
                              target="_blank"
                              rel="noopener noreferrer"
                              className="text-blue-400 hover:text-blue-300 flex items-center gap-1"
                            >
                              {analysis.result.projectUrl}
                              <ExternalLink className="w-4 h-4" />
                            </a>
                          </div>
                        </div>
                      )}

                      {analysis.result.repositoryUrl && (
                        <div className="flex items-center justify-between p-3 bg-white/5 rounded-xl">
                          <span className="text-gray-300">Repository:</span>
                          <div className="flex items-center gap-2">
                            <a
                              href={analysis.result.repositoryUrl}
                              target="_blank"
                              rel="noopener noreferrer"
                              className="text-blue-400 hover:text-blue-300 flex items-center gap-1"
                            >
                              {analysis.result.repositoryUrl}
                              <ExternalLink className="w-4 h-4" />
                            </a>
                          </div>
                        </div>
                      )}

                      {analysis.result.sourceCodeTag && (
                        <div className="flex items-center justify-between p-3 bg-white/5 rounded-xl">
                          <span className="text-gray-300">Tag:</span>
                          <span className="text-white font-mono bg-purple-500/20 px-3 py-1 rounded-lg">
                            {analysis.result.sourceCodeTag}
                          </span>
                        </div>
                      )}

                      {analysis.result.sourceCodePath && (
                        <div className="flex items-center justify-between p-3 bg-white/5 rounded-xl">
                          <span className="text-gray-300">Path:</span>
                          <span className="text-white font-mono bg-green-500/20 px-3 py-1 rounded-lg">
                            {analysis.result.sourceCodePath}
                          </span>
                        </div>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="bg-white/10 backdrop-blur-xl rounded-2xl p-6 border border-white/20">
                <div className="flex justify-between items-center mb-4">
                  <h3 className="text-lg font-semibold text-white">
                    JSON Response
                  </h3>
                  <button
                    onClick={() =>
                      copyToClipboard(JSON.stringify(results, null, 2))
                    }
                    className="px-4 py-2 bg-white/10 hover:bg-white/20 text-gray-300 rounded-lg transition-all duration-200 flex items-center gap-2"
                  >
                    {copied ? (
                      <Check className="w-4 h-4" />
                    ) : (
                      <Copy className="w-4 h-4" />
                    )}
                    {copied ? "Copied!" : "Copy"}
                  </button>
                </div>
                <pre className="text-gray-300 text-sm overflow-x-auto bg-black/30 p-4 rounded-xl">
                  <code>{JSON.stringify(results, null, 2)}</code>
                </pre>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
};

export default PurlAnalyzer;

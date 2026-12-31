package com.gbeatty.arxivexplorer.network;

import com.gbeatty.arxivexplorer.BuildConfig;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class ArxivAPI {

    private static final String baseURL = "https://export.arxiv.org/api/";
    private static final String querySegment = "query";
    private static final long BUSY_WAIT_MILLIS = 5000;
    private static OkHttpClient client;

    public static OkHttpClient getClient() {
        if (client == null) {
            // arXiv can take more than half a minute to answer.
            client = new OkHttpClient.Builder()
                    .connectTimeout(20, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .addInterceptor(ArxivAPI::retryWhenBusy)
                    .build();
        }
        return client;
    }

    /**
     * arXiv refuses requests when it is busy or gets several within seconds. Tries once more then.
     */
    private static Response retryWhenBusy(Interceptor.Chain chain) throws IOException {
        Request request = chain.request().newBuilder()
                .header("User-Agent", "arXiv-eXplorer/" + BuildConfig.VERSION_NAME + " (Android)")
                .build();
        Response response = chain.proceed(request);
        if (response.code() != 429 && response.code() != 503) return response;

        response.close();
        try {
            Thread.sleep(BUSY_WAIT_MILLIS);
        } catch (InterruptedException e) {
            throw new InterruptedIOException();
        }
        return chain.proceed(request);
    }

    public static void searchPapersFromCategory(String catKey, String category, String sortOrder,
                                                String sortBy, int maxResults, Callback call) {


        HttpUrl.Builder urlBuilder = HttpUrl.parse(baseURL).newBuilder();
        urlBuilder.addPathSegment(querySegment);

        String query = "";

        query = addANDParamToQuery(query, catKey, category);

        urlBuilder.addQueryParameter("search_query", query);
        urlBuilder.addEncodedQueryParameter("sortOrder", sortOrder);
        urlBuilder.addEncodedQueryParameter("sortBy", sortBy);
        urlBuilder.addEncodedQueryParameter("max_results", String.valueOf(maxResults));

        String url = urlBuilder.build().toString();

        Request request = new Request.Builder()
                .url(url)
                .build();

        getClient().newCall(request).enqueue(call);
    }

    private static String addANDParamToQuery(String query, String key, String param) {
        if (param == null || param.equals("")) return query;
        if (query.equals("")) {
            query = query + key + ":" + param;
        } else {
            query = query + " " + "AND" + " " + key + ":" + param;
        }
        return query;
    }

    private static String addORParamToQuery(String query, String key, String param) {
        if (param == null || param.equals("")) return query;
        if (query.equals("")) {
            query = query + key + ":" + param;
        } else {
            query = query + " " + "OR" + " " + key + ":" + param;
        }
        return query;
    }

    public static void searchMultipleCategories(String[] catKeys, String[] categories,
                                                String sortOrder,
                                                String sortBy,
                                                int maxResults,
                                                Callback call) {

        HttpUrl.Builder urlBuilder = HttpUrl.parse(baseURL).newBuilder();
        urlBuilder.addPathSegment(querySegment);

        String query = "";

        if (categories != null && catKeys != null) {
            for (int i = 0; i < categories.length; i++) {
                query = addORParamToQuery(query, catKeys[i], categories[i]);
            }
        }

        urlBuilder.addQueryParameter("search_query", query);
        urlBuilder.addEncodedQueryParameter("sortOrder", sortOrder);
        urlBuilder.addEncodedQueryParameter("sortBy", sortBy);
        urlBuilder.addEncodedQueryParameter("max_results", String.valueOf(maxResults));

        String url = urlBuilder.build().toString();
        Request request = new Request.Builder()
                .url(url)
                .build();

        getClient().newCall(request).enqueue(call);
    }

    /**
     * arXiv finds papers with any of the words unless told otherwise, so ask for all of them.
     * Searches with "quotes" or AND/OR/ANDNOT are left as typed.
     */
    static String allWordsQuery(String searchQuery) {
        String text = searchQuery.trim();
        if (text.contains("\"") || text.matches(".*\\b(AND|OR|ANDNOT)\\b.*")) return "all:" + text;
        String query = "";
        for (String word : text.split("\\s+")) {
            query = addANDParamToQuery(query, "all", word);
        }
        return query;
    }

    public static void searchAll(String searchQuery,
                                 String sortOrder,
                                 String sortBy,
                                 int maxResults,
                                 Callback call) {

        HttpUrl.Builder urlBuilder = HttpUrl.parse(baseURL).newBuilder();
        urlBuilder.addPathSegment(querySegment);

        String query = allWordsQuery(searchQuery);

        urlBuilder.addQueryParameter("search_query", query);
        urlBuilder.addEncodedQueryParameter("sortOrder", sortOrder);
        urlBuilder.addEncodedQueryParameter("sortBy", sortBy);
        urlBuilder.addEncodedQueryParameter("max_results", String.valueOf(maxResults));


        String url = urlBuilder.build().toString();

        Request request = new Request.Builder()
                .url(url)
                .build();

        getClient().newCall(request).enqueue(call);

    }


    public static void downloadFileFromURL(String url, Callback call) {

        // arXiv's own answers and papers saved by older versions contain http links.
        Request request = new Request.Builder()
                .url(url.replaceFirst("^http://", "https://"))
                .build();
        getClient().newCall(request).enqueue(call);
    }

    public static void paginateQuery(String query, int start, Callback call) {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(query).newBuilder();
        urlBuilder.setQueryParameter("start", String.valueOf(start));
        String url = urlBuilder.build().toString();

        Request request = new Request.Builder()
                .url(url)
                .build();
        getClient().newCall(request).enqueue(call);
    }

}

import file.FileHandler;
import request.HttpRequestHandler;
import request.HttpRequestParser;
import response.HttpResponseHandler;
import server.TcpServer;

private static final String DIRECTORY_FLAG = "--directory";
private static final String ARG_FLAG_PREFIX = "--";

void main(final String[] args) {

    final var argumentsAsMap = parseArgs(args);
    final var rootDirectory = argumentsAsMap.get(DIRECTORY_FLAG);
    System.out.println("Root directory: " + rootDirectory);

    final var httpRequestParser = new HttpRequestParser();
    final var httpRequestHandler = new HttpRequestHandler(new HttpResponseHandler(), new FileHandler(rootDirectory));
    try {
        new TcpServer(httpRequestParser, httpRequestHandler);
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}

static Map<String, String> parseArgs(final String[] args) {

    final var options = new HashMap<String, String>();

    for (int i = 0; i < args.length; i++) {

        final String argFlag = args[i];
        if (argFlag.startsWith(ARG_FLAG_PREFIX)) {

            final var argValue = i + 1;
            if (argValue >= args.length || args[argValue].startsWith(ARG_FLAG_PREFIX)) {
                throw new IllegalArgumentException(
                        argFlag + " requires a value"
                );
            }

            options.put(argFlag, args[++i]);
        }
    }

    return options;
}

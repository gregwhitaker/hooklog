import { HomePage } from "../pages/HomePage";
import { EndpointPage } from "../pages/EndpointPage";
import { RequestPage } from "../pages/RequestPage";

export function App() {
  const path = window.location.pathname;
  if (path.startsWith("/endpoints/")) {
    return <EndpointPage publicId={decodeURIComponent(path.split("/")[2] ?? "")} />;
  }
  if (path.startsWith("/requests/")) {
    return <RequestPage requestId={decodeURIComponent(path.split("/")[2] ?? "")} />;
  }
  return <HomePage />;
}

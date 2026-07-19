import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Diggecard Support",
  description: "Administrasjon av supporthenvendelser",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="nb">
      <body>{children}</body>
    </html>
  );
}

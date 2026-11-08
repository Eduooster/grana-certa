import { useContext } from "react";
import { AuthContext } from "../context/AuthContext";
import { AuthContextData } from "../types/auth.types";

export function useAuth(): AuthContextData {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error(
      'useAuth deve ser utilizado dentro do AuthProvider'
    );
  }

  return context;
}


import { Text, View } from "react-native";
import Feather from "@expo/vector-icons/Feather";

import {
  CreditCardInvoices,
  type CreditCardInvoice,
} from "./CreditCardInvoices";
import { colors } from "@/constants/colors";

type UpcomingCommitment = {
  id: string;
  title: string;
  date: string;
  amount: number;
  icon: "home" | "wifi" | "tv";
};

type UpcomingCommitmentsProps = {
  invoices: CreditCardInvoice[];
  commitments: readonly UpcomingCommitment[];
  onInvoicePress?: (invoice: CreditCardInvoice) => void;
};
const currencyFormatter = new Intl.NumberFormat("pt-BR", {
  style: "currency",
  currency: "BRL",
});

export function UpcomingCommitments({
  invoices,
  commitments,
  onInvoicePress,
}: UpcomingCommitmentsProps) {
  return (
    <View>
      <View className="mb-3 mt-2 flex-row items-center">
        <View className="mr-2 h-8 w-8 items-center justify-center rounded-xl bg-appBackground">
          <Feather
            name="calendar"
            size={16}
            color={colors.primary}
          />
        </View>

        <View className="flex-1">
          <Text className="text-base font-bold tracking-tight text-textPrimary">
            Próximos compromissos
          </Text>

          <Text className="mt-0.5 text-xs text-textSecondary">
            Despesas previstas para os próximos dias.
          </Text>
        </View>
      </View>

      <View
        className="overflow-hidden rounded-[22px] border border-appBorder bg-appSurface"
        style={{
          shadowColor: colors.primary,
          shadowOffset: { width: 0, height: 5 },
          shadowOpacity: 0.05,
          shadowRadius: 12,
          elevation: 2,
        }}
      >
        <View className="p-3">
          <CreditCardInvoices
            invoices={invoices}
            onInvoicePress={onInvoicePress}
          />
        </View>

        {commitments.length > 0 && (
          <View className="px-4 pb-1">
            <Text className="mb-1 text-xs font-semibold text-textSecondary">
              OUTROS COMPROMISSOS
            </Text>

            {commitments.map((commitment, index) => (
              <View
                key={commitment.id}
                className={`flex-row items-center py-4 ${
                  index < commitments.length - 1
                    ? "border-b border-appBorder"
                    : ""
                }`}
              >
                <View className="h-10 w-10 items-center justify-center rounded-xl bg-appBackground">
                  <Feather
                    name={commitment.icon}
                    size={18}
                    color={colors.primary}
                  />
                </View>

                <View className="ml-3 flex-1">
                  <Text className="text-sm font-semibold text-textPrimary">
                    {commitment.title}
                  </Text>

                  <Text className="mt-1 text-xs text-textSecondary">
                    {commitment.date}
                  </Text>
                </View>

                <Text className="text-sm font-bold text-textPrimary">
                  {currencyFormatter.format(commitment.amount)}
                </Text>
              </View>
            ))}
          </View>
        )}
      </View>
    </View>
  );
}
